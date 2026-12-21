package com.example.dwaya9rib.data.model

data class PharmacyEntity(
    val id: Int,
    val name: String,
    val address: String,
    val phone: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val open: Boolean = true,
    val isPharmacyOnDuty: Boolean = false
)

object DemoPharmacies {
    val all: List<PharmacyEntity> = emptyList()
    val pharmacyById: Map<Int, PharmacyEntity> = emptyMap()
}
