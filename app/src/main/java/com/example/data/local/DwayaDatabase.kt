package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CityEntity
import com.example.data.model.PharmacyEntity

@Database(
  entities = [CityEntity::class, PharmacyEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class DwayaDatabase : RoomDatabase() {
  abstract fun dwayaDao(): DwayaDao

  companion object {
    @Volatile private var INSTANCE: DwayaDatabase? = null

    fun getInstance(context: Context): DwayaDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                DwayaDatabase::class.java,
                "dwaya_9rib.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
