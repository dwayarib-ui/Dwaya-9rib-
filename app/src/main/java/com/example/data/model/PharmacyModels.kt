package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PharmacyType(val label: String) {
  NORMALE("Normale"),
  DE_GARDE("De Garde"),
  DE_NUIT("De Nuit"),
}

enum class StatusFilter(val label: String) {
  TOUTES("Toutes"),
  DE_GARDE("De Garde"),
  DE_NUIT("Pharmacies de Nuit"),
  OUVERTES("Ouvertes maintenant"),
}

@Entity(tableName = "cities")
data class CityEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val latitude: Double,
  val longitude: Double,
)

@Entity(tableName = "pharmacies")
data class PharmacyEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val cityName: String,
  val quartier: String,
  val address: String,
  val phone: String,
  val whatsapp: String,
  val type: String, // PharmacyType.name
  val isOpen: Boolean = true,
  val rating: Double = 4.0,
  val reviewCount: Int = 12,
  val userRating: Int = 0, // 0 if user hasn't rated yet, 1..5 otherwise
  val latitude: Double = 32.2994,
  val longitude: Double = -9.2372,
) {
  val pharmacyType: PharmacyType
    get() = runCatching { PharmacyType.valueOf(type) }.getOrDefault(PharmacyType.NORMALE)
}

object SeedData {
  // Default cities: Safi, Essaouira, Casablanca (NO Marrakech)
  val defaultCities =
    listOf(
      CityEntity(name = "Safi", latitude = 32.2994, longitude = -9.2372),
      CityEntity(name = "Essaouira", latitude = 31.5085, longitude = -9.7695),
      CityEntity(name = "Casablanca", latitude = 33.5731, longitude = -7.5898),
    )

  // Exact default pharmacies requested by user
  val defaultPharmacies =
    listOf(
      PharmacyEntity(
        name = "Pharmacie Bab Doukkala",
        cityName = "Safi",
        quartier = "Mhlola",
        address = "Avenue Bab Doukkala, Quartier Mhlola, Safi",
        phone = "0612345678",
        whatsapp = "212612345678",
        type = PharmacyType.DE_GARDE.name,
        isOpen = true,
        rating = 4.5,
        reviewCount = 42,
        userRating = 0,
        latitude = 32.2950,
        longitude = -9.2385,
      ),
      PharmacyEntity(
        name = "Pharmacie de Nuit Safi",
        cityName = "Safi",
        quartier = "Kechla",
        address = "Boulevard de la Kechla, Safi",
        phone = "0655555555",
        whatsapp = "212655555555",
        type = PharmacyType.DE_NUIT.name,
        isOpen = true,
        rating = 4.0,
        reviewCount = 28,
        userRating = 0,
        latitude = 32.3075,
        longitude = -9.2290,
      ),
      PharmacyEntity(
        name = "Pharmacie Mogador",
        cityName = "Essaouira",
        quartier = "Medina",
        address = "Avenue de l'Istiqlal, Médina, Essaouira",
        phone = "0623456789",
        whatsapp = "212623456789",
        type = PharmacyType.NORMALE.name,
        isOpen = true,
        rating = 4.8,
        reviewCount = 64,
        userRating = 0,
        latitude = 31.5050,
        longitude = -9.7715,
      ),
      PharmacyEntity(
        name = "Pharmacie de Nuit Essaouira",
        cityName = "Essaouira",
        quartier = "Bab Doukkala Essaouira",
        address = "Place Bab Doukkala, Essaouira",
        phone = "0666666666",
        whatsapp = "212666666666",
        type = PharmacyType.DE_NUIT.name,
        isOpen = true,
        rating = 4.2,
        reviewCount = 31,
        userRating = 0,
        latitude = 31.5150,
        longitude = -9.7625,
      ),
    )
}
