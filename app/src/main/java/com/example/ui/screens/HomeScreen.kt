package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StatusFilter
import com.example.ui.components.DwayaLogoHeader
import com.example.ui.components.PharmacyCard
import com.example.ui.components.PharmacyMapSection
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.DutyRed
import com.example.ui.theme.DutyRedContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmergencyBg
import com.example.ui.theme.EmergencyBorder
import com.example.ui.theme.EmergencyText
import com.example.ui.theme.NightNavy
import com.example.ui.theme.NightNavyContainer
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenContainer
import com.example.ui.util.IntentActions
import com.example.viewmodel.DwayaUiState

@Composable
fun HomeScreen(
  state: DwayaUiState,
  snackbarHostState: SnackbarHostState,
  onSearchChange: (String) -> Unit,
  onSelectCity: (String?) -> Unit,
  onSelectFilter: (StatusFilter) -> Unit,
  onMapPinClick: (Int) -> Unit,
  onClearMapSelection: () -> Unit,
  onRatePharmacy: (Int, Int) -> Unit,
  onOpenAdmin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val selectedMapPharmacy =
    state.selectedMapPharmacyId?.let { id -> state.filteredPharmacies.firstOrNull { it.id == id } }
  val cityLabel = state.selectedCity ?: "Maroc"

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header with Logo + Subtitle + Admin button
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            DwayaLogoHeader(
              subtitle = stringResource(R.string.app_subtitle),
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = onOpenAdmin,
              modifier = Modifier.testTag("admin_nav_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, CrispBorder),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = stringResource(R.string.admin_button),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        // Search bar
        item {
          OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
            placeholder = {
              Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Rechercher",
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (state.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchChange("") },
                  modifier = Modifier.testTag("home_search_clear"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Effacer la recherche",
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = CrispBorder,
              ),
          )
        }

        // Interactive Map Section on top of Home
        item {
          PharmacyMapSection(
            pharmacies = state.filteredPharmacies,
            selectedCityLabel = cityLabel,
            selectedPharmacy = selectedMapPharmacy,
            onPinClick = onMapPinClick,
            onClearSelection = onClearMapSelection,
            onWhatsAppClick = { IntentActions.openWhatsApp(context, it) },
            onCallClick = { IntentActions.openDialer(context, it.phone) },
            onGoogleMapsClick = { IntentActions.openGoogleMaps(context, it) },
          )
        }

        // City selector chips (Toutes + Safi, Essaouira, Casablanca + admin-added cities)
        item {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationCity,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Villes",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = state.selectedCity == null,
                onClick = { onSelectCity(null) },
                label = {
                  Text(
                    text = stringResource(R.string.city_all),
                    style = MaterialTheme.typography.labelLarge,
                  )
                },
                shape = RoundedCornerShape(50),
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = state.selectedCity == null,
                    borderColor = CrispBorder,
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.testTag("city_chip_all"),
              )
              state.cities.forEach { city ->
                val isSelected = state.selectedCity.equals(city.name, ignoreCase = true)
                FilterChip(
                  selected = isSelected,
                  onClick = { onSelectCity(city.name) },
                  label = {
                    Text(
                      text = city.name,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  },
                  shape = RoundedCornerShape(50),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = MaterialTheme.colorScheme.surface,
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = Color.White,
                    ),
                  border =
                    FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = isSelected,
                      borderColor = CrispBorder,
                      selectedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier = Modifier.testTag("city_chip_${city.name.lowercase()}"),
                )
              }
            }
          }
        }

        // Status filter chips (Toutes / De Garde / Pharmacies de Nuit / Ouvertes maintenant)
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatusFilter.entries.forEach { filter ->
              val selected = state.selectedFilter == filter
              val (activeBg, activeFg, icon) =
                when (filter) {
                  StatusFilter.TOUTES ->
                    Triple(MaterialTheme.colorScheme.primary, Color.White, null)
                  StatusFilter.DE_GARDE ->
                    Triple(DutyRed, Color.White, Icons.Rounded.MedicalServices)
                  StatusFilter.DE_NUIT ->
                    Triple(NightNavy, Color.White, Icons.Rounded.Bedtime)
                  StatusFilter.OUVERTES ->
                    Triple(OpenGreen, Color.White, Icons.Rounded.CheckCircle)
                }
              val inactiveBg =
                when (filter) {
                  StatusFilter.DE_GARDE -> DutyRedContainer.copy(alpha = 0.55f)
                  StatusFilter.DE_NUIT -> NightNavyContainer.copy(alpha = 0.55f)
                  StatusFilter.OUVERTES -> OpenGreenContainer.copy(alpha = 0.55f)
                  StatusFilter.TOUTES -> MaterialTheme.colorScheme.surface
                }
              val inactiveFg =
                when (filter) {
                  StatusFilter.DE_GARDE -> DutyRed
                  StatusFilter.DE_NUIT -> NightNavy
                  StatusFilter.OUVERTES -> OpenGreen
                  StatusFilter.TOUTES -> MaterialTheme.colorScheme.onSurface
                }

              FilterChip(
                selected = selected,
                onClick = { onSelectFilter(filter) },
                leadingIcon =
                  icon?.let {
                    {
                      Icon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (selected) activeFg else inactiveFg,
                      )
                    }
                  },
                label = {
                  Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                  )
                },
                shape = RoundedCornerShape(14.dp),
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = inactiveBg,
                    labelColor = inactiveFg,
                    selectedContainerColor = activeBg,
                    selectedLabelColor = activeFg,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = if (filter == StatusFilter.TOUTES) CrispBorder else Color.Transparent,
                    selectedBorderColor = activeBg,
                  ),
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
              )
            }
          }
        }

        // Section count header
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Pharmacies disponibles",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = EmeraldContainer,
            ) {
              Text(
                text = "${state.filteredPharmacies.size}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
        }

        // Pharmacy list or friendly empty state
        if (state.filteredPharmacies.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(24.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, CrispBorder),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_empty_city),
                  contentDescription = "Aucune pharmacie",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.height(140.dp).fillMaxWidth(),
                )
                Text(
                  text = stringResource(R.string.empty_city_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stringResource(R.string.empty_city_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                OutlinedButton(
                  onClick = onOpenAdmin,
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text("Ajouter via Admin")
                }
              }
            }
          }
        } else {
          items(items = state.filteredPharmacies, key = { it.id }) { pharmacy ->
            PharmacyCard(
              pharmacy = pharmacy,
              highlighted = state.selectedMapPharmacyId == pharmacy.id,
              onRate = { stars -> onRatePharmacy(pharmacy.id, stars) },
              onWhatsAppClick = { IntentActions.openWhatsApp(context, pharmacy) },
              onCallClick = { IntentActions.openDialer(context, pharmacy.phone) },
              onGoogleMapsClick = { IntentActions.openGoogleMaps(context, pharmacy) },
            )
          }
        }

        // Emergency Footer
        item {
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { IntentActions.callEmergency15(context) }
                .testTag("home_emergency_footer"),
            shape = RoundedCornerShape(18.dp),
            color = EmergencyBg,
            border = BorderStroke(1.dp, EmergencyBorder),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Appeler le 15",
                tint = EmergencyText,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.footer_emergency),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = EmergencyText,
                textAlign = TextAlign.Center,
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
        }
      }
    }
  }
}
