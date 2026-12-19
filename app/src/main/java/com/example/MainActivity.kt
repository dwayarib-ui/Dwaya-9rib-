package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DwayaRepository
import com.example.data.local.DwayaDatabase
import com.example.data.local.PreferencesRepository
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalScreen
import com.example.ui.theme.Dwaya9ribTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.DwayaViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = DwayaDatabase.getInstance(applicationContext)
    val preferences = PreferencesRepository(applicationContext)
    val repository = DwayaRepository(database.dwayaDao(), preferences)

    setContent {
      Dwaya9ribTheme {
        val viewModel: DwayaViewModel = viewModel(factory = DwayaViewModel.factory(repository))
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
          viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
          }
        }

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          Crossfade(targetState = uiState.currentScreen, label = "screenTransition") { screen ->
            when (screen) {
              AppScreen.LOADING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
              }
              AppScreen.LEGAL -> {
                LegalScreen(onAccept = viewModel::acceptLegal)
              }
              AppScreen.HOME -> {
                HomeScreen(
                  state = uiState,
                  snackbarHostState = snackbarHostState,
                  onSearchChange = viewModel::updateSearchQuery,
                  onSelectCity = viewModel::selectCity,
                  onSelectFilter = viewModel::selectStatusFilter,
                  onMapPinClick = viewModel::selectMapPharmacy,
                  onClearMapSelection = { viewModel.selectMapPharmacy(null) },
                  onRatePharmacy = viewModel::ratePharmacy,
                  onOpenAdmin = viewModel::openAdmin,
                )
              }
              AppScreen.ADMIN -> {
                AdminScreen(
                  state = uiState,
                  snackbarHostState = snackbarHostState,
                  onBack = viewModel::navigateBackToHome,
                  onUnlock = viewModel::unlockAdmin,
                  onClearPinError = viewModel::clearPinError,
                  onLogout = viewModel::lockAdmin,
                  onAddCity = viewModel::addCity,
                  onDeleteCity = viewModel::deleteCity,
                  onSavePharmacy = viewModel::savePharmacy,
                  onDeletePharmacy = viewModel::deletePharmacy,
                )
              }
            }
          }
        }
      }
    }
  }
}
