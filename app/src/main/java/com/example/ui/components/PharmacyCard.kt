package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PharmacyEntity
import com.example.data.model.PharmacyType
import com.example.ui.theme.CallBlue
import com.example.ui.theme.ClosedSlate
import com.example.ui.theme.ClosedSlateContainer
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.DutyRed
import com.example.ui.theme.DutyRedContainer
import com.example.ui.theme.NightNavy
import com.example.ui.theme.NightNavyContainer
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenContainer
import com.example.ui.theme.StarAmber
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale

data class StatusBadgeStyle(
  val label: String,
  val containerColor: Color,
  val contentColor: Color,
  val icon: ImageVector,
)

@Composable
fun pharmacyStatusStyle(pharmacy: PharmacyEntity): StatusBadgeStyle {
  return when (pharmacy.pharmacyType) {
    PharmacyType.DE_GARDE ->
      StatusBadgeStyle(
        label = stringResource(R.string.badge_de_garde),
        containerColor = DutyRedContainer,
        contentColor = DutyRed,
        icon = Icons.Rounded.MedicalServices,
      )
    PharmacyType.DE_NUIT ->
      StatusBadgeStyle(
        label = stringResource(R.string.badge_de_nuit),
        containerColor = NightNavyContainer,
        contentColor = NightNavy,
        icon = Icons.Rounded.Bedtime,
      )
    PharmacyType.NORMALE ->
      if (pharmacy.isOpen) {
        StatusBadgeStyle(
          label = stringResource(R.string.badge_open),
          containerColor = OpenGreenContainer,
          contentColor = OpenGreen,
          icon = Icons.Rounded.CheckCircle,
        )
      } else {
        StatusBadgeStyle(
          label = stringResource(R.string.badge_closed),
          containerColor = ClosedSlateContainer,
          contentColor = ClosedSlate,
          icon = Icons.Rounded.Schedule,
        )
      }
  }
}

@Composable
fun PharmacyStatusBadge(pharmacy: PharmacyEntity, modifier: Modifier = Modifier) {
  val style = pharmacyStatusStyle(pharmacy)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = style.containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = style.icon,
        contentDescription = null,
        tint = style.contentColor,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = style.label,
        style = MaterialTheme.typography.labelMedium,
        color = style.contentColor,
      )
    }
  }
}

@Composable
fun PharmacyCard(
  pharmacy: PharmacyEntity,
  onRate: (Int) -> Unit,
  onWhatsAppClick: () -> Unit,
  onCallClick: () -> Unit,
  onGoogleMapsClick: () -> Unit,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
) {
  val borderColor =
    if (highlighted) MaterialTheme.colorScheme.primary else CrispBorder
  val borderWidth = if (highlighted) 2.dp else 1.dp

  Card(
    modifier = modifier.fillMaxWidth().testTag("pharmacy_card_${pharmacy.id}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 5.dp else 1.5.dp),
    border = BorderStroke(borderWidth, borderColor),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top row: Badge + City pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PharmacyStatusBadge(pharmacy = pharmacy)
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = pharmacy.cityName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Pharmacy name
      Text(
        text = pharmacy.name,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Quartier
      Text(
        text = "Quartier : ${pharmacy.quartier}",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.primary,
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Address row
      Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
          imageVector = Icons.Rounded.LocationOn,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp).padding(top = 1.dp),
        )
        Text(
          text = pharmacy.address,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Phone row
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Call,
          contentDescription = null,
          tint = CallBlue,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = pharmacy.phone,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable(onClick = onCallClick)
              .padding(vertical = 2.dp),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Interactive 1-5 Star Rating Row
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, CrispBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              val activeStars =
                if (pharmacy.userRating > 0) pharmacy.userRating else pharmacy.rating.toInt()
              for (star in 1..5) {
                val filled = star <= activeStars
                IconButton(
                  onClick = { onRate(star) },
                  modifier = Modifier.testTag("star_${pharmacy.id}_$star"),
                ) {
                  Icon(
                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Noter $star sur 5",
                    tint = if (filled) StarAmber else StarEmpty,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = String.format(Locale.US, "%.1f", pharmacy.rating),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${pharmacy.reviewCount} avis",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          if (pharmacy.userRating > 0) {
            Text(
              text = "Votre note : ${pharmacy.userRating}/5 (enregistrée)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(start = 6.dp, bottom = 2.dp),
            )
          } else {
            Text(
              text = "Appuyez sur une étoile pour noter",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 6.dp, bottom = 2.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Primary 2 Buttons: WhatsApp (Green) + Appeler / 3iyyet (Blue)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onWhatsAppClick,
          modifier = Modifier.weight(1f).testTag("whatsapp_button_${pharmacy.id}"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = WhatsAppGreen,
              contentColor = Color.White,
            ),
          contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Chat,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_whatsapp),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }

        Button(
          onClick = onCallClick,
          modifier = Modifier.weight(1f).testTag("call_button_${pharmacy.id}"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = CallBlue,
              contentColor = Color.White,
            ),
          contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Call,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_call),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Voir sur Google Maps button
      OutlinedButton(
        onClick = onGoogleMapsClick,
        modifier = Modifier.fillMaxWidth().testTag("maps_button_${pharmacy.id}"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CrispBorder),
        colors =
          ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
          ),
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Map,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.action_google_maps),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
