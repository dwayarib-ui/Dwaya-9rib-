package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DwayaBrandMark
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmergencyBg
import com.example.ui.theme.EmergencyBorder
import com.example.ui.theme.EmergencyText
import com.example.ui.util.IntentActions

@Composable
fun LegalScreen(onAccept: () -> Unit, modifier: Modifier = Modifier) {
  var isChecked by rememberSaveable { mutableStateOf(false) }
  val context = LocalContext.current

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Hero visual card with Moroccan pharmacy art
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(210.dp)
              .clip(RoundedCornerShape(26.dp))
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_legal_hero),
            contentDescription = "Illustration pharmacie Dwaya 9rib",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f))
                  )
                )
          )
          Surface(
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
            shape = RoundedCornerShape(50),
            color = EmeraldContainer.copy(alpha = 0.96f),
          ) {
            Text(
              text = stringResource(R.string.welcome_badge_darija),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
          Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            DwayaBrandMark(size = 46.dp)
            Column {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Terms card
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CrispBorder),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldContainer,
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              Column {
                Text(
                  text = stringResource(R.string.legal_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Informations importantes • Chirout l'isti3mal",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CrispBorder)
            Spacer(modifier = Modifier.height(14.dp))

            TermBullet(
              title = "Données locales & hors ligne",
              body =
                "Dwaya 9rib fonctionne avec des données enregistrées localement sur votre téléphone (Safi, Essaouira, Casablanca). Les notes et modifications Admin sont conservées sur l'appareil.",
            )
            Spacer(modifier = Modifier.height(10.dp))
            TermBullet(
              title = "Horaires & Pharmacies de Garde",
              body =
                "Les informations (de garde, de nuit, ouvert/fermé) sont fournies à titre indicatif. Qbel ma temchi, 3iyyet b téléphoun wlla WhatsApp bach t'akked.",
            )
            Spacer(modifier = Modifier.height(10.dp))
            TermBullet(
              title = "Responsabilité médicale",
              body =
                "Cette application est un annuaire pratique et ne remplace en aucun cas l'avis d'un médecin ou d'un pharmacien.",
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Emergency 15 highlight
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { IntentActions.callEmergency15(context) }
                  .testTag("legal_emergency_15"),
              shape = RoundedCornerShape(14.dp),
              color = EmergencyBg,
              border = BorderStroke(1.dp, EmergencyBorder),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Call,
                  contentDescription = "Appeler le 15",
                  tint = EmergencyText,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = stringResource(R.string.footer_emergency),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = EmergencyText,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Checkbox row (full-row clickable, >=48dp touch target)
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable { isChecked = !isChecked }
              .testTag("legal_checkbox_row"),
          shape = RoundedCornerShape(18.dp),
          color =
            if (isChecked) EmeraldContainer.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = if (isChecked) 1.5.dp else 1.dp,
              color = if (isChecked) MaterialTheme.colorScheme.primary else CrispBorder,
            ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = isChecked,
              onCheckedChange = { isChecked = it },
              colors =
                CheckboxDefaults.colors(
                  checkedColor = MaterialTheme.colorScheme.primary,
                  uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
              modifier = Modifier.testTag("legal_checkbox"),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.legal_checkbox_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accept button
        Button(
          onClick = onAccept,
          enabled = isChecked,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("legal_accept_button"),
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = Color.White,
              disabledContainerColor = MaterialTheme.colorScheme.outline,
              disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          contentPadding = PaddingValues(horizontal = 24.dp),
        ) {
          Text(
            text = stringResource(R.string.legal_accept_button),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun TermBullet(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = "• $title",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(start = 12.dp),
    )
  }
}
