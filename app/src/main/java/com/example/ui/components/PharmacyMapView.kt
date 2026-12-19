package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PharmacyEntity
import com.example.data.model.PharmacyType
import com.example.ui.theme.CallBlue
import com.example.ui.theme.ClosedSlate
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.DutyRed
import com.example.ui.theme.MapBuilding
import com.example.ui.theme.MapCoast
import com.example.ui.theme.MapLand
import com.example.ui.theme.MapOcean
import com.example.ui.theme.MapPark
import com.example.ui.theme.MapRoadCasing
import com.example.ui.theme.MapRoadMajor
import com.example.ui.theme.MapRoadMinor
import com.example.ui.theme.NightNavy
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.StarAmber
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 100% offline, zero-API-key OpenStreetMap-inspired interactive vector map showing pharmacy pins
 * projected from real lat/lng coordinates with pan, zoom, and clickable marker previews.
 */
@Composable
fun PharmacyMapSection(
  pharmacies: List<PharmacyEntity>,
  selectedCityLabel: String,
  selectedPharmacy: PharmacyEntity?,
  onPinClick: (Int) -> Unit,
  onClearSelection: () -> Unit,
  onWhatsAppClick: (PharmacyEntity) -> Unit,
  onCallClick: (PharmacyEntity) -> Unit,
  onGoogleMapsClick: (PharmacyEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var zoom by remember(selectedCityLabel) { mutableFloatStateOf(1f) }
  var panX by remember(selectedCityLabel) { mutableFloatStateOf(0f) }
  var panY by remember(selectedCityLabel) { mutableFloatStateOf(0f) }

  Column(modifier = modifier.fillMaxWidth()) {
    Card(
      modifier = Modifier.fillMaxWidth().testTag("pharmacy_map_card"),
      shape = RoundedCornerShape(24.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      border = BorderStroke(1.dp, CrispBorder),
      colors = CardDefaults.cardColors(containerColor = MapLand),
    ) {
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                panX = (panX + dragAmount.x).coerceIn(-220f, 220f)
                panY = (panY + dragAmount.y).coerceIn(-160f, 160f)
              }
            }
      ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Background stylized cartography (Atlantic coast of Morocco + urban road grid + parks)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val ox = panX * 0.45f
          val oy = panY * 0.45f

          // Land base
          drawRect(color = MapLand, size = size)

          // Atlantic Ocean strip on the western side (authentic for Safi, Essaouira & Casablanca)
          val oceanPath =
            Path().apply {
              moveTo(0f, 0f)
              lineTo((w * 0.16f + ox).coerceIn(0f, w * 0.45f), 0f)
              cubicTo(
                w * 0.22f + ox,
                h * 0.32f + oy,
                w * 0.11f + ox,
                h * 0.65f + oy,
                w * 0.19f + ox,
                h,
              )
              lineTo(0f, h)
              close()
            }
          drawPath(path = oceanPath, color = MapOcean)

          // Coastal shoreline accent
          val coastLine =
            Path().apply {
              moveTo((w * 0.16f + ox).coerceIn(0f, w * 0.45f), 0f)
              cubicTo(
                w * 0.22f + ox,
                h * 0.32f + oy,
                w * 0.11f + ox,
                h * 0.65f + oy,
                w * 0.19f + ox,
                h,
              )
            }
          drawPath(path = coastLine, color = MapCoast, style = Stroke(width = 6f))

          // Green park zones
          drawRoundRect(
            color = MapPark,
            topLeft = Offset(w * 0.64f + ox, h * 0.14f + oy),
            size = Size(w * 0.22f * zoom, h * 0.24f * zoom),
            cornerRadius = CornerRadius(26f, 26f),
          )
          drawRoundRect(
            color = MapPark,
            topLeft = Offset(w * 0.30f + ox, h * 0.68f + oy),
            size = Size(w * 0.18f * zoom, h * 0.20f * zoom),
            cornerRadius = CornerRadius(22f, 22f),
          )

          // Subtle city blocks
          val blockPositions =
            listOf(
              Offset(0.28f, 0.18f) to Size(0.11f, 0.14f),
              Offset(0.43f, 0.14f) to Size(0.14f, 0.12f),
              Offset(0.28f, 0.40f) to Size(0.15f, 0.18f),
              Offset(0.48f, 0.35f) to Size(0.12f, 0.16f),
              Offset(0.66f, 0.48f) to Size(0.18f, 0.16f),
              Offset(0.55f, 0.68f) to Size(0.14f, 0.18f),
              Offset(0.75f, 0.72f) to Size(0.16f, 0.15f),
            )
          blockPositions.forEach { (pos, sz) ->
            drawRoundRect(
              color = MapBuilding,
              topLeft = Offset(w * pos.x + ox, h * pos.y + oy),
              size = Size(w * sz.width, h * sz.height),
              cornerRadius = CornerRadius(8f, 8f),
            )
          }

          // Minor grid streets
          val step = 52f * zoom.coerceIn(0.8f, 1.8f)
          var x = (ox % step) - step
          while (x < w + step) {
            if (x > w * 0.16f + ox) {
              drawLine(MapRoadMinor, Offset(x, 0f), Offset(x + 28f, h), strokeWidth = 2.5f)
            }
            x += step
          }
          var y = (oy % step) - step
          while (y < h + step) {
            drawLine(
              MapRoadMinor,
              Offset((w * 0.16f + ox).coerceAtLeast(0f), y),
              Offset(w, y - 18f),
              strokeWidth = 2.5f,
            )
            y += step
          }

          // Major arterial roads with OSM-style casing
          val majorPaths =
            listOf(
              Pair(Offset(w * 0.22f + ox, 0f), Offset(w * 0.56f + ox, h)),
              Pair(Offset(w * 0.18f + ox, h * 0.56f + oy), Offset(w, h * 0.28f + oy)),
              Pair(Offset(w * 0.62f + ox, 0f), Offset(w * 0.88f + ox, h)),
              Pair(Offset(w * 0.17f + ox, h * 0.84f + oy), Offset(w, h * 0.62f + oy)),
            )
          majorPaths.forEach { (start, end) ->
            drawLine(MapRoadCasing, start, end, strokeWidth = 14f, cap = StrokeCap.Round)
          }
          majorPaths.forEach { (start, end) ->
            drawLine(MapRoadMajor, start, end, strokeWidth = 9f, cap = StrokeCap.Round)
          }

          // Roundabout landmark
          val hub = Offset(w * 0.50f + ox, h * 0.44f + oy)
          drawCircle(MapRoadCasing, radius = 16f, center = hub)
          drawCircle(MapRoadMajor, radius = 12f, center = hub)
          drawCircle(MapPark, radius = 6f, center = hub)
        }

        // Compute normalized marker positions from actual coordinates
        val pinPositions =
          remember(pharmacies, widthPx, heightPx, zoom, panX, panY) {
            if (pharmacies.isEmpty()) {
              emptyList()
            } else {
              val minLat = pharmacies.minOf { it.latitude }
              val maxLat = pharmacies.maxOf { it.latitude }
              val minLng = pharmacies.minOf { it.longitude }
              val maxLng = pharmacies.maxOf { it.longitude }
              val latSpan = (maxLat - minLat).takeIf { it > 0.002 } ?: 0.04
              val lngSpan = (maxLng - minLng).takeIf { it > 0.002 } ?: 0.04

              val padX = widthPx * 0.24f
              val padY = heightPx * 0.25f
              val usableW = (widthPx - padX * 2f).coerceAtLeast(1f)
              val usableH = (heightPx - padY * 2f).coerceAtLeast(1f)
              val centerX = widthPx / 2f
              val centerY = heightPx / 2f

              pharmacies.mapIndexed { idx, p ->
                val rawX =
                  if (pharmacies.size == 1) 0.5f
                  else ((p.longitude - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                val rawY =
                  if (pharmacies.size == 1) 0.48f
                  else (1f - ((p.latitude - minLat) / latSpan)).toFloat().coerceIn(0f, 1f)

                val basePxX = padX + rawX * usableW
                val basePxY = padY + rawY * usableH

                // Apply zoom around center and drag offset
                val finalX = (centerX + (basePxX - centerX) * zoom + panX).coerceIn(36f, widthPx - 36f)
                val finalY = (centerY + (basePxY - centerY) * zoom + panY).coerceIn(58f, heightPx - 36f)
                Triple(p, finalX, finalY + if (idx % 2 == 1 && pharmacies.size > 4) 6f else 0f)
              }
            }
          }

        // Top-left city & map badge
        Surface(
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
          shape = RoundedCornerShape(50),
          color = Color.White.copy(alpha = 0.94f),
          border = BorderStroke(1.dp, CrispBorder),
          shadowElevation = 2.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Explore,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "$selectedCityLabel • ${pharmacies.size} pharmacie${if (pharmacies.size > 1) "s" else ""}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Bottom-left subtle legend chip
        Surface(
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
          shape = RoundedCornerShape(10.dp),
          color = Color.White.copy(alpha = 0.92f),
          border = BorderStroke(1.dp, CrispBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LegendDot(color = DutyRed, label = "Garde")
            LegendDot(color = NightNavy, label = "Nuit")
            LegendDot(color = OpenGreen, label = "Ouvert")
          }
        }

        // Zoom & recenter controls (48dp touch targets)
        Column(
          modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, CrispBorder),
            shadowElevation = 2.dp,
          ) {
            Column {
              IconButton(
                onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.0f) },
                modifier = Modifier.testTag("map_zoom_in"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = "Zoom avant",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = { zoom = (zoom - 0.25f).coerceAtLeast(0.75f) },
                modifier = Modifier.testTag("map_zoom_out"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Remove,
                  contentDescription = "Zoom arrière",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = {
                  zoom = 1f
                  panX = 0f
                  panY = 0f
                },
                modifier = Modifier.testTag("map_recenter"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MyLocation,
                  contentDescription = "Recentrer la carte",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        // Render clickable pharmacy marker pins
        pinPositions.forEach { (pharmacy, pxX, pxY) ->
          val isSelected = selectedPharmacy?.id == pharmacy.id
          val pinColor =
            when (pharmacy.pharmacyType) {
              PharmacyType.DE_GARDE -> DutyRed
              PharmacyType.DE_NUIT -> NightNavy
              PharmacyType.NORMALE -> if (pharmacy.isOpen) OpenGreen else ClosedSlate
            }
          val pinSize by
            animateDpAsState(
              targetValue = if (isSelected) 40.dp else 32.dp,
              animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
              label = "pinSize",
            )
          val halfTouchPx = with(density) { 24.dp.roundToPx() }

          Box(
            modifier =
              Modifier.offset {
                  IntOffset(pxX.roundToInt() - halfTouchPx, pxY.roundToInt() - halfTouchPx)
                }
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = { onPinClick(pharmacy.id) })
                .testTag("map_pin_${pharmacy.id}"),
            contentAlignment = Alignment.Center,
          ) {
            if (isSelected) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(CircleShape)
                    .background(pinColor.copy(alpha = 0.22f))
              )
            }
            Box(
              modifier =
                Modifier.size(pinSize)
                  .shadow(elevation = if (isSelected) 6.dp else 3.dp, shape = CircleShape)
                  .clip(CircleShape)
                  .background(Color.White)
                  .padding(2.5.dp)
                  .clip(CircleShape)
                  .background(pinColor),
              contentAlignment = Alignment.Center,
            ) {
              val icon =
                when (pharmacy.pharmacyType) {
                  PharmacyType.DE_NUIT -> Icons.Rounded.Bedtime
                  else -> Icons.Rounded.MedicalServices
                }
              Icon(
                imageVector = icon,
                contentDescription = "${pharmacy.name} — ${pharmacy.cityName}",
                tint = Color.White,
                modifier = Modifier.size(if (isSelected) 20.dp else 16.dp),
              )
            }
          }
        }

        // Subtle helper hint when no pins exist
        if (pharmacies.isEmpty()) {
          Surface(
            modifier = Modifier.align(Alignment.Center),
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, CrispBorder),
          ) {
            Text(
              text = "Aucun repère pour $selectedCityLabel",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
      }
    }

    // Floating preview card when user taps a pin on the map
    AnimatedVisibility(
      visible = selectedPharmacy != null,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      selectedPharmacy?.let { p ->
        Card(
          modifier =
            Modifier.fillMaxWidth().padding(top = 10.dp).testTag("map_selected_preview"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
          elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              PharmacyStatusBadge(pharmacy = p)
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Star,
                  contentDescription = null,
                  tint = StarAmber,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "${String.format(Locale.US, "%.1f", p.rating)} (${p.reviewCount})",
                  style = MaterialTheme.typography.labelMedium,
                )
                IconButton(onClick = onClearSelection) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fermer l'aperçu",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Text(
              text = p.name,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${p.quartier} • ${p.cityName} • ${p.phone}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onWhatsAppClick(p) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
              ) {
                Icon(Icons.Rounded.Chat, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("WhatsApp", style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              Button(
                onClick = { onCallClick(p) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CallBlue),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
              ) {
                Icon(Icons.Rounded.Call, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("3iyyet", style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              OutlinedButton(
                onClick = { onGoogleMapsClick(p) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrispBorder),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp),
              ) {
                Icon(
                  Icons.Rounded.Map,
                  contentDescription = stringResource(R.string.action_google_maps),
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
