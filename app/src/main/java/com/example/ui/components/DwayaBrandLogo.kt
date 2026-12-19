package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark

@Composable
fun DwayaBrandMark(modifier: Modifier = Modifier, size: Dp = 44.dp) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(size * 0.28f))
        .background(
          Brush.linearGradient(
            colors = listOf(EmeraldLight, EmeraldPrimary, EmeraldPrimaryDark)
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.62f)) {
      val w = this.size.width
      val h = this.size.height
      val armThickness = w * 0.34f
      val corner = CornerRadius(w * 0.10f, w * 0.10f)

      // Horizontal bar of pharmacy cross
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(0f, (h - armThickness) / 2f),
        size = Size(w, armThickness),
        cornerRadius = corner,
      )
      // Vertical bar of pharmacy cross
      drawRoundRect(
        color = Color.White,
        topLeft = Offset((w - armThickness) / 2f, 0f),
        size = Size(armThickness, h),
        cornerRadius = corner,
      )
      // Center emerald pin dot
      drawCircle(
        color = EmeraldPrimary,
        radius = w * 0.125f,
        center = Offset(w / 2f, h / 2f),
      )
    }
  }
}

@Composable
fun DwayaLogoHeader(
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    DwayaBrandMark(size = 44.dp)
    Column {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Dwaya 9rib",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Box(
          modifier =
            Modifier.size(7.dp)
              .clip(RoundedCornerShape(50))
              .background(EmeraldPrimary)
        )
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
