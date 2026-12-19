package com.example.data

import com.example.data.local.DwayaDao
import com.example.data.local.PreferencesRepository
import com.example.data.model.CityEntity
import com.example.data.model.PharmacyEntity
import com.example.data.model.PharmacyType
import com.example.data.model.SeedData
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DwayaRepository(
  private val dao: DwayaDao,
  private val preferences: PreferencesRepository,
) {
  val cities: Flow<List<CityEntity>> = dao.observeCities()
  val pharmacies: Flow<List<PharmacyEntity>> = dao.observePharmacies()
  val legalAccepted: Flow<Boolean> = preferences.legalAccepted

  suspend fun ensureSeeded() {
    val alreadySeeded = preferences.initialSeedDone.first()
    if (!alreadySeeded) {
      if (dao.countCities() == 0) {
        dao.insertCities(SeedData.defaultCities)
      }
      if (dao.countPharmacies() == 0) {
        dao.insertPharmacies(SeedData.defaultPharmacies)
      }
      preferences.markInitialSeedDone()
    }
  }

  suspend fun acceptLegal() {
    preferences.setLegalAccepted(true)
  }

  suspend fun addCity(name: String): Boolean {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return false
    val existing = dao.observeCities().first()
    if (existing.any { it.name.equals(trimmed, ignoreCase = true) }) return false
    val coords = defaultCoordsForCity(trimmed, existing.size)
    dao.insertCity(
      CityEntity(name = trimmed, latitude = coords.first, longitude = coords.second)
    )
    return true
  }

  suspend fun deleteCity(city: CityEntity) {
    dao.deletePharmaciesByCity(city.name)
    dao.deleteCityById(city.id)
  }

  suspend fun addPharmacy(
    name: String,
    cityName: String,
    quartier: String,
    address: String,
    phone: String,
    whatsapp: String,
    type: PharmacyType,
    isOpen: Boolean,
    rating: Double,
  ) {
    val cities = dao.observeCities().first()
    val city = cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }
    val countInCity = dao.observePharmacies().first().count { it.cityName == cityName }
    val baseLat = city?.latitude ?: 32.2994
    val baseLng = city?.longitude ?: -9.2372
    // Offset slightly so pins in the same city do not stack directly on top of each other
    val angle = (countInCity * 1.45)
    val offsetLat = kotlin.math.sin(angle) * 0.0085
    val offsetLng = kotlin.math.cos(angle) * 0.0095

    val normalizedPhone = phone.trim()
    val normalizedWa = normalizeWhatsApp(whatsapp.ifBlank { normalizedPhone })

    dao.insertPharmacy(
      PharmacyEntity(
        name = name.trim(),
        cityName = cityName.trim(),
        quartier = quartier.trim(),
        address = address.trim(),
        phone = normalizedPhone,
        whatsapp = normalizedWa,
        type = type.name,
        isOpen = if (type == PharmacyType.NORMALE) isOpen else true,
        rating = ((rating.coerceIn(1.0, 5.0)) * 10).roundToInt() / 10.0,
        reviewCount = 1,
        userRating = 0,
        latitude = baseLat + offsetLat,
        longitude = baseLng + offsetLng,
      )
    )
  }

  suspend fun updatePharmacy(pharmacy: PharmacyEntity) {
    val normalizedWa = normalizeWhatsApp(pharmacy.whatsapp.ifBlank { pharmacy.phone })
    dao.updatePharmacy(
      pharmacy.copy(
        name = pharmacy.name.trim(),
        quartier = pharmacy.quartier.trim(),
        address = pharmacy.address.trim(),
        phone = pharmacy.phone.trim(),
        whatsapp = normalizedWa,
        rating = ((pharmacy.rating.coerceIn(1.0, 5.0)) * 10).roundToInt() / 10.0,
      )
    )
  }

  suspend fun deletePharmacy(id: Int) {
    dao.deletePharmacyById(id)
  }

  suspend fun ratePharmacy(pharmacyId: Int, stars: Int) {
    val clamped = stars.coerceIn(1, 5)
    val current = dao.getPharmacyById(pharmacyId) ?: return
    val newCount: Int
    val newRating: Double
    if (current.userRating == 0) {
      newCount = current.reviewCount + 1
      newRating = ((current.rating * current.reviewCount) + clamped) / newCount
    } else {
      newCount = current.reviewCount.coerceAtLeast(1)
      val sumWithoutOld = (current.rating * newCount) - current.userRating
      newRating = ((sumWithoutOld + clamped) / newCount).coerceIn(1.0, 5.0)
    }
    val rounded = (newRating * 10).roundToInt() / 10.0
    dao.updatePharmacy(
      current.copy(rating = rounded, reviewCount = newCount, userRating = clamped)
    )
  }

  private fun normalizeWhatsApp(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
      digits.startsWith("212") -> digits
      digits.startsWith("0") && digits.length >= 9 -> "212" + digits.drop(1)
      else -> digits
    }
  }

  private fun defaultCoordsForCity(name: String, seedIndex: Int): Pair<Double, Double> {
    val lower = name.lowercase()
    return when {
      "safi" in lower -> 32.2994 to -9.2372
      "essaouira" in lower -> 31.5085 to -9.7695
      "casablanca" in lower || "casa" in lower -> 33.5731 to -7.5898
      "rabat" in lower -> 34.0209 to -6.8416
      "agadir" in lower -> 30.4278 to -9.5981
      "tanger" in lower -> 35.7595 to -5.8340
      "fes" in lower || "fès" in lower -> 34.0181 to -5.0078
      "el jadida" in lower -> 33.2316 to -8.5007
      else -> (32.10 + (seedIndex % 5) * 0.45) to (-8.90 + (seedIndex % 4) * 0.55)
    }
  }
}
