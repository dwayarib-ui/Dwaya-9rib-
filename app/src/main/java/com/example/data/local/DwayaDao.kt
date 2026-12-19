package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CityEntity
import com.example.data.model.PharmacyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DwayaDao {
  @Query("SELECT * FROM cities ORDER BY id ASC")
  fun observeCities(): Flow<List<CityEntity>>

  @Query("SELECT COUNT(*) FROM cities")
  suspend fun countCities(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCity(city: CityEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCities(cities: List<CityEntity>)

  @Query("DELETE FROM cities WHERE id = :id")
  suspend fun deleteCityById(id: Int)

  @Query("SELECT * FROM pharmacies ORDER BY id DESC")
  fun observePharmacies(): Flow<List<PharmacyEntity>>

  @Query("SELECT COUNT(*) FROM pharmacies")
  suspend fun countPharmacies(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPharmacy(pharmacy: PharmacyEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPharmacies(pharmacies: List<PharmacyEntity>)

  @Update
  suspend fun updatePharmacy(pharmacy: PharmacyEntity)

  @Query("DELETE FROM pharmacies WHERE id = :id")
  suspend fun deletePharmacyById(id: Int)

  @Query("DELETE FROM pharmacies WHERE cityName = :cityName")
  suspend fun deletePharmaciesByCity(cityName: String)

  @Query("SELECT * FROM pharmacies WHERE id = :id LIMIT 1")
  suspend fun getPharmacyById(id: Int): PharmacyEntity?
}
