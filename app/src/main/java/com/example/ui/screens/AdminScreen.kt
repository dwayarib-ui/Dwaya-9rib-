package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CityEntity
import com.example.data.model.PharmacyEntity
import com.example.data.model.PharmacyType
import com.example.ui.components.PharmacyStatusBadge
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.DutyRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.StarAmber
import com.example.viewmodel.DwayaUiState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
  state: DwayaUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onUnlock: (String) -> Unit,
  onClearPinError: () -> Unit,
  onLogout: () -> Unit,
  onAddCity: (String) -> Unit,
  onDeleteCity: (CityEntity) -> Unit,
  onSavePharmacy: (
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
  ) -> Unit,
  onDeletePharmacy: (PharmacyEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  if (!state.isAdminUnlocked) {
    AdminPinGate(
      hasError = state.adminPinError,
      onBack = onBack,
      onUnlock = onUnlock,
      onClearError = onClearPinError,
      modifier = modifier,
    )
    return
  }

  var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Pharmacies, 1 = Villes
  var showPharmacySheet by remember { mutableStateOf(false) }
  var editingPharmacy by remember { mutableStateOf<PharmacyEntity?>(null) }
  var pharmacyToDelete by remember { mutableStateOf<PharmacyEntity?>(null) }
  var cityToDelete by remember { mutableStateOf<CityEntity?>(null) }
  var newCityName by rememberSaveable { mutableStateOf("") }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.admin_title),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Retour à l'accueil",
            )
          }
        },
        actions = {
          IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
            Icon(
              imageVector = Icons.Rounded.Logout,
              contentDescription = stringResource(R.string.admin_logout),
              tint = DutyRed,
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    },
    floatingActionButton = {
      if (selectedTab == 0) {
        ExtendedFloatingActionButton(
          onClick = {
            editingPharmacy = null
            showPharmacySheet = true
          },
          icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
          text = { Text("Ajouter pharmacie") },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = Color.White,
          modifier = Modifier.testTag("admin_add_pharmacy_fab"),
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(modifier = Modifier.fillMaxSize().widthIn(max = 620.dp)) {
        // Quick summary metrics row
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminStatCard(
            label = "Villes",
            value = "${state.cities.size}",
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            label = "Pharmacies",
            value = "${state.allPharmacies.size}",
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            label = "De Garde",
            value = "${state.allPharmacies.count { it.pharmacyType == PharmacyType.DE_GARDE }}",
            modifier = Modifier.weight(1f),
          )
        }

        // Tabs: Pharmacies / Villes
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text(stringResource(R.string.admin_tab_pharmacies)) },
            modifier = Modifier.testTag("admin_tab_pharmacies"),
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text(stringResource(R.string.admin_tab_cities)) },
            modifier = Modifier.testTag("admin_tab_cities"),
          )
        }

        if (selectedTab == 0) {
          // Pharmacies CRUD list
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (state.allPharmacies.isEmpty()) {
              item {
                Text(
                  text = "Aucune pharmacie enregistrée. Appuyez sur \"Ajouter pharmacie\".",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(vertical = 24.dp),
                )
              }
            } else {
              items(items = state.allPharmacies, key = { it.id }) { pharmacy ->
                Card(
                  modifier = Modifier.fillMaxWidth().testTag("admin_pharmacy_item_${pharmacy.id}"),
                  shape = RoundedCornerShape(18.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, CrispBorder),
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      PharmacyStatusBadge(pharmacy = pharmacy)
                      Row {
                        IconButton(
                          onClick = {
                            editingPharmacy = pharmacy
                            showPharmacySheet = true
                          },
                          modifier = Modifier.testTag("admin_edit_pharmacy_${pharmacy.id}"),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Modifier ${pharmacy.name}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                        IconButton(
                          onClick = { pharmacyToDelete = pharmacy },
                          modifier = Modifier.testTag("admin_delete_pharmacy_${pharmacy.id}"),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Supprimer ${pharmacy.name}",
                            tint = DutyRed,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                      }
                    }
                    Text(
                      text = pharmacy.name,
                      style = MaterialTheme.typography.titleMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${pharmacy.cityName} • ${pharmacy.quartier} • ${pharmacy.phone}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text =
                        "Note : ${String.format(Locale.US, "%.1f", pharmacy.rating)}/5 (${pharmacy.reviewCount} avis)",
                      style = MaterialTheme.typography.labelSmall,
                      color = StarAmber,
                    )
                  }
                }
              }
            }
          }
        } else {
          // Cities CRUD tab
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CrispBorder),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = "Ajouter une ville",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedTextField(
                      value = newCityName,
                      onValueChange = { newCityName = it },
                      placeholder = { Text("Ex: Agadir, Rabat...") },
                      singleLine = true,
                      modifier = Modifier.weight(1f).testTag("admin_city_input"),
                      shape = RoundedCornerShape(14.dp),
                    )
                    Button(
                      onClick = {
                        if (newCityName.isNotBlank()) {
                          onAddCity(newCityName.trim())
                          newCityName = ""
                        }
                      },
                      enabled = newCityName.isNotBlank(),
                      shape = RoundedCornerShape(14.dp),
                      modifier = Modifier.height(52.dp).testTag("admin_add_city_button"),
                    ) {
                      Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Ajouter")
                    }
                  }
                }
              }
            }

            items(items = state.cities, key = { it.id }) { city ->
              val count = state.allPharmacies.count { it.cityName.equals(city.name, ignoreCase = true) }
              Card(
                modifier = Modifier.fillMaxWidth().testTag("admin_city_item_${city.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CrispBorder),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = EmeraldContainer,
                      modifier = Modifier.size(38.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = Icons.Rounded.LocationCity,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                    Column {
                      Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleMedium,
                      )
                      Text(
                        text = "$count pharmacie${if (count > 1) "s" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  IconButton(
                    onClick = { cityToDelete = city },
                    modifier = Modifier.testTag("admin_delete_city_${city.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = "Supprimer ${city.name}",
                      tint = DutyRed,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Delete pharmacy confirmation
  pharmacyToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { pharmacyToDelete = null },
      title = { Text("Supprimer la pharmacie ?") },
      text = { Text("Voulez-vous vraiment supprimer \"${target.name}\" ?") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeletePharmacy(target)
            pharmacyToDelete = null
          }
        ) {
          Text("Supprimer", color = DutyRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { pharmacyToDelete = null }) { Text("Annuler") }
      },
    )
  }

  // Delete city confirmation
  cityToDelete?.let { target ->
    val attachedCount =
      state.allPharmacies.count { it.cityName.equals(target.name, ignoreCase = true) }
    AlertDialog(
      onDismissRequest = { cityToDelete = null },
      title = { Text("Supprimer \"${target.name}\" ?") },
      text = {
        Text(
          if (attachedCount > 0)
            "Cette ville contient $attachedCount pharmacie(s) qui seront également supprimées."
          else "Confirmez la suppression de cette ville."
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCity(target)
            cityToDelete = null
          }
        ) {
          Text("Supprimer", color = DutyRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { cityToDelete = null }) { Text("Annuler") }
      },
    )
  }

  // Add / Edit Pharmacy modal sheet
  if (showPharmacySheet) {
    PharmacyEditorSheet(
      existing = editingPharmacy,
      cities = state.cities,
      onDismiss = { showPharmacySheet = false },
      onSave = { name, cityName, quartier, address, phone, whatsapp, type, isOpen, rating ->
        onSavePharmacy(
          editingPharmacy,
          name,
          cityName,
          quartier,
          address,
          phone,
          whatsapp,
          type,
          isOpen,
          rating,
        )
        showPharmacySheet = false
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminPinGate(
  hasError: Boolean,
  onBack: () -> Unit,
  onUnlock: (String) -> Unit,
  onClearError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pin by rememberSaveable { mutableStateOf("") }
  var passwordVisible by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.admin_title)) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_pin_back")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CrispBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmeraldContainer,
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Accès Administrateur",
            style = MaterialTheme.typography.headlineSmall,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Entrez le code d'accès pour gérer les villes et les pharmacies.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(18.dp))

          OutlinedTextField(
            value = pin,
            onValueChange = {
              pin = it
              if (hasError) onClearError()
            },
            label = { Text(stringResource(R.string.admin_code_label)) },
            isError = hasError,
            supportingText =
              if (hasError) {
                { Text(stringResource(R.string.admin_wrong_code), color = DutyRed) }
              } else null,
            visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector =
                    if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = "Afficher/masquer le code",
                )
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("admin_pin_input"),
          )

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = { onUnlock(pin) },
            enabled = pin.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_unlock_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          ) {
            Text(
              text = stringResource(R.string.admin_unlock_button),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, CrispBorder),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PharmacyEditorSheet(
  existing: PharmacyEntity?,
  cities: List<CityEntity>,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    cityName: String,
    quartier: String,
    address: String,
    phone: String,
    whatsapp: String,
    type: PharmacyType,
    isOpen: Boolean,
    rating: Double,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var cityName by remember {
    mutableStateOf(existing?.cityName ?: cities.firstOrNull()?.name ?: "Safi")
  }
  var quartier by remember { mutableStateOf(existing?.quartier ?: "") }
  var address by remember { mutableStateOf(existing?.address ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var whatsapp by remember { mutableStateOf(existing?.whatsapp ?: "") }
  var type by remember { mutableStateOf(existing?.pharmacyType ?: PharmacyType.NORMALE) }
  var isOpen by remember { mutableStateOf(existing?.isOpen ?: true) }
  var rating by remember { mutableDoubleStateOf(existing?.rating ?: 4.0) }
  var cityDropdownExpanded by remember { mutableStateOf(false) }

  val isFormValid =
    name.isNotBlank() && cityName.isNotBlank() && quartier.isNotBlank() && phone.isNotBlank()

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = if (existing == null) "Nouvelle Pharmacie" else "Modifier la Pharmacie",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Nom de la pharmacie *") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
      )

      // City dropdown
      ExposedDropdownMenuBox(
        expanded = cityDropdownExpanded,
        onExpandedChange = { cityDropdownExpanded = it },
      ) {
        OutlinedTextField(
          value = cityName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Ville *") },
          trailingIcon = {
            ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityDropdownExpanded)
          },
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth()
              .testTag("editor_city_dropdown"),
        )
        ExposedDropdownMenu(
          expanded = cityDropdownExpanded,
          onDismissRequest = { cityDropdownExpanded = false },
        ) {
          cities.forEach { city ->
            DropdownMenuItem(
              text = { Text(city.name) },
              onClick = {
                cityName = city.name
                cityDropdownExpanded = false
              },
            )
          }
        }
      }

      OutlinedTextField(
        value = quartier,
        onValueChange = { quartier = it },
        label = { Text("Quartier *") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_quartier_input"),
      )

      OutlinedTextField(
        value = address,
        onValueChange = { address = it },
        label = { Text("Adresse complète") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_address_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Téléphone *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("editor_phone_input"),
        )
        OutlinedTextField(
          value = whatsapp,
          onValueChange = { whatsapp = it },
          label = { Text("WhatsApp") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("editor_whatsapp_input"),
        )
      }

      Text(text = "Type de pharmacie", style = MaterialTheme.typography.titleSmall)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PharmacyType.entries.forEach { option ->
          FilterChip(
            selected = type == option,
            onClick = { type = option },
            label = { Text(option.label, maxLines = 1) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.White,
              ),
            modifier = Modifier.testTag("editor_type_${option.name.lowercase()}"),
          )
        }
      }

      if (type == PharmacyType.NORMALE) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = if (isOpen) "Statut : Ouvert" else "Statut : Fermé",
            style = MaterialTheme.typography.bodyMedium,
          )
          Switch(checked = isOpen, onCheckedChange = { isOpen = it })
        }
      }

      Column {
        val roundedRating = (rating * 10).roundToInt() / 10.0
        Text(
          text = "Note initiale : ${String.format(Locale.US, "%.1f", roundedRating)} / 5",
          style = MaterialTheme.typography.titleSmall,
        )
        Slider(
          value = rating.toFloat(),
          onValueChange = { rating = ((it * 2f).roundToInt() / 2.0) },
          valueRange = 1f..5f,
          steps = 7,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Button(
        onClick = {
          onSave(
            name,
            cityName,
            quartier,
            address.ifBlank { "Quartier $quartier, $cityName" },
            phone,
            whatsapp.ifBlank { phone },
            type,
            isOpen,
            rating,
          )
        },
        enabled = isFormValid,
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("editor_save_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Text(
          text = if (existing == null) "Enregistrer" else "Mettre à jour",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
