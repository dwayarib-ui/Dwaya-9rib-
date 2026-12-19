package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DwayaRepository
import com.example.data.model.CityEntity
import com.example.data.model.PharmacyEntity
import com.example.data.model.PharmacyType
import com.example.data.model.StatusFilter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
  LOADING,
  LEGAL,
  HOME,
  ADMIN,
}

data class DwayaUiState(
  val currentScreen: AppScreen = AppScreen.LOADING,
  val cities: List<CityEntity> = emptyList(),
  val allPharmacies: List<PharmacyEntity> = emptyList(),
  val filteredPharmacies: List<PharmacyEntity> = emptyList(),
  val searchQuery: String = "",
  val selectedCity: String? = null, // null == Toutes
  val selectedFilter: StatusFilter = StatusFilter.TOUTES,
  val selectedMapPharmacyId: Int? = null,
  val isAdminUnlocked: Boolean = false,
  val adminPinError: Boolean = false,
  val adminSearchQuery: String = "",
)

class DwayaViewModel(private val repository: DwayaRepository) : ViewModel() {

  private val _currentScreen = MutableStateFlow(AppScreen.LOADING)
  private val _searchQuery = MutableStateFlow("")
  private val _selectedCity = MutableStateFlow<String?>(null)
  private val _selectedFilter = MutableStateFlow(StatusFilter.TOUTES)
  private val _selectedMapPharmacyId = MutableStateFlow<Int?>(null)
  private val _isAdminUnlocked = MutableStateFlow(false)
  private val _adminPinError = MutableStateFlow(false)
  private val _adminSearchQuery = MutableStateFlow("")

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private var legalInitialized = false

  val uiState: StateFlow<DwayaUiState> =
    combine(
        _currentScreen,
        repository.cities,
        repository.pharmacies,
        combine(_searchQuery, _selectedCity, _selectedFilter) { q, c, f -> Triple(q, c, f) },
        combine(_selectedMapPharmacyId, _isAdminUnlocked, _adminPinError, _adminSearchQuery) {
          mapId,
          unlocked,
          pinErr,
          adminQ ->
          listOf<Any?>(mapId, unlocked, pinErr, adminQ)
        },
      ) { screen, cities, pharmacies, filters, extras ->
        val (query, city, statusFilter) = filters
        val mapId = extras[0] as Int?
        val unlocked = extras[1] as Boolean
        val pinErr = extras[2] as Boolean
        val adminQ = extras[3] as String

        val normalizedQuery = query.trim().lowercase()
        val filtered =
          pharmacies.filter { pharmacy ->
            val matchesCity = city == null || pharmacy.cityName.equals(city, ignoreCase = true)
            val matchesStatus =
              when (statusFilter) {
                StatusFilter.TOUTES -> true
                StatusFilter.DE_GARDE -> pharmacy.pharmacyType == PharmacyType.DE_GARDE
                StatusFilter.DE_NUIT -> pharmacy.pharmacyType == PharmacyType.DE_NUIT
                StatusFilter.OUVERTES -> pharmacy.isOpen
              }
            val matchesQuery =
              normalizedQuery.isEmpty() ||
                pharmacy.name.lowercase().contains(normalizedQuery) ||
                pharmacy.cityName.lowercase().contains(normalizedQuery) ||
                pharmacy.quartier.lowercase().contains(normalizedQuery) ||
                pharmacy.address.lowercase().contains(normalizedQuery)
            matchesCity && matchesStatus && matchesQuery
          }

        val validMapId = mapId?.takeIf { id -> filtered.any { it.id == id } }

        DwayaUiState(
          currentScreen = screen,
          cities = cities,
          allPharmacies = pharmacies,
          filteredPharmacies = filtered,
          searchQuery = query,
          selectedCity = city,
          selectedFilter = statusFilter,
          selectedMapPharmacyId = validMapId,
          isAdminUnlocked = unlocked,
          adminPinError = pinErr,
          adminSearchQuery = adminQ,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DwayaUiState(),
      )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      repository.legalAccepted.collect { accepted ->
        if (!legalInitialized) {
          legalInitialized = true
          _currentScreen.value = if (accepted) AppScreen.HOME else AppScreen.LEGAL
        }
      }
    }
  }

  fun acceptLegal() {
    viewModelScope.launch {
      repository.acceptLegal()
      _currentScreen.value = AppScreen.HOME
    }
  }

  fun openAdmin() {
    _adminPinError.value = false
    _currentScreen.value = AppScreen.ADMIN
  }

  fun navigateBackToHome() {
    _currentScreen.value = AppScreen.HOME
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectCity(cityName: String?) {
    _selectedCity.value = if (_selectedCity.value == cityName) null else cityName
    _selectedMapPharmacyId.value = null
  }

  fun selectStatusFilter(filter: StatusFilter) {
    _selectedFilter.value = filter
  }

  fun selectMapPharmacy(id: Int?) {
    _selectedMapPharmacyId.value = if (_selectedMapPharmacyId.value == id) null else id
  }

  fun ratePharmacy(pharmacyId: Int, stars: Int) {
    viewModelScope.launch {
      repository.ratePharmacy(pharmacyId, stars)
      _snackbarEvents.emit("Chokran ! Note $stars/5 enregistrée.")
    }
  }

  fun unlockAdmin(code: String) {
    if (code.trim() == ADMIN_ACCESS_CODE) {
      _isAdminUnlocked.value = true
      _adminPinError.value = false
    } else {
      _adminPinError.value = true
    }
  }

  fun clearPinError() {
    _adminPinError.value = false
  }

  fun lockAdmin() {
    _isAdminUnlocked.value = false
    _adminPinError.value = false
    _adminSearchQuery.value = ""
    _currentScreen.value = AppScreen.HOME
  }

  fun updateAdminSearchQuery(query: String) {
    _adminSearchQuery.value = query
  }

  fun addCity(name: String) {
    viewModelScope.launch {
      val added = repository.addCity(name)
      if (added) {
        _snackbarEvents.emit("Ville \"$name\" ajoutée.")
      } else {
        _snackbarEvents.emit("Ville invalide ou déjà existante.")
      }
    }
  }

  fun deleteCity(city: CityEntity) {
    viewModelScope.launch {
      if (_selectedCity.value.equals(city.name, ignoreCase = true)) {
        _selectedCity.value = null
      }
      repository.deleteCity(city)
      _snackbarEvents.emit("Ville \"${city.name}\" supprimée.")
    }
  }

  fun savePharmacy(
    existing: PharmacyEntity?,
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
    viewModelScope.launch {
      if (existing == null) {
        repository.addPharmacy(
          name = name,
          cityName = cityName,
          quartier = quartier,
          address = address,
          phone = phone,
          whatsapp = whatsapp,
          type = type,
          isOpen = isOpen,
          rating = rating,
        )
        _snackbarEvents.emit("Pharmacie \"$name\" ajoutée.")
      } else {
        repository.updatePharmacy(
          existing.copy(
            name = name,
            cityName = cityName,
            quartier = quartier,
            address = address,
            phone = phone,
            whatsapp = whatsapp,
            type = type.name,
            isOpen = if (type == PharmacyType.NORMALE) isOpen else true,
            rating = rating,
          )
        )
        _snackbarEvents.emit("Pharmacie \"$name\" modifiée.")
      }
    }
  }

  fun deletePharmacy(pharmacy: PharmacyEntity) {
    viewModelScope.launch {
      if (_selectedMapPharmacyId.value == pharmacy.id) {
        _selectedMapPharmacyId.value = null
      }
      repository.deletePharmacy(pharmacy.id)
      _snackbarEvents.emit("Pharmacie \"${pharmacy.name}\" supprimée.")
    }
  }

  companion object {
    // Local Admin Gate code requested explicitly in the user brief
    private const val ADMIN_ACCESS_CODE = "ahrif2000"

    fun factory(repository: DwayaRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return DwayaViewModel(repository) as T
        }
      }
  }
}
