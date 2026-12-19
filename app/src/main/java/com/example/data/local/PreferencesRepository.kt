package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dwayaDataStore by preferencesDataStore(name = "dwaya_prefs")

class PreferencesRepository(private val context: Context) {
  private val legalAcceptedKey = booleanPreferencesKey("legal_accepted")
  private val seededKey = booleanPreferencesKey("initial_seed_done")

  val legalAccepted: Flow<Boolean> =
    context.dwayaDataStore.data.map { prefs -> prefs[legalAcceptedKey] ?: false }

  val initialSeedDone: Flow<Boolean> =
    context.dwayaDataStore.data.map { prefs -> prefs[seededKey] ?: false }

  suspend fun setLegalAccepted(accepted: Boolean) {
    context.dwayaDataStore.edit { prefs -> prefs[legalAcceptedKey] = accepted }
  }

  suspend fun markInitialSeedDone() {
    context.dwayaDataStore.edit { prefs -> prefs[seededKey] = true }
  }
}
