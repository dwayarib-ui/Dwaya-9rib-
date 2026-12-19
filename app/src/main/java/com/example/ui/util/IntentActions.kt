package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.model.PharmacyEntity

object IntentActions {
  fun openDialer(context: Context, phone: String) {
    val cleanPhone = phone.filter { it.isDigit() || it == '+' }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
    launchSafely(context, intent, "Impossible d'ouvrir le téléphone.")
  }

  fun callEmergency15(context: Context) {
    openDialer(context, "15")
  }

  fun openWhatsApp(context: Context, pharmacy: PharmacyEntity) {
    val digits = pharmacy.whatsapp.ifBlank { pharmacy.phone }.filter { it.isDigit() }
    val international =
      when {
        digits.startsWith("212") -> digits
        digits.startsWith("0") && digits.length >= 9 -> "212" + digits.drop(1)
        else -> digits
      }
    val message =
      Uri.encode("Salam ${pharmacy.name}, wach rakom meftouhin db? (via Dwaya 9rib)")
    val uri = Uri.parse("https://wa.me/$international?text=$message")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    launchSafely(context, intent, "Impossible d'ouvrir WhatsApp.")
  }

  fun openGoogleMaps(context: Context, pharmacy: PharmacyEntity) {
    val query = Uri.encode("${pharmacy.name}, ${pharmacy.address}, ${pharmacy.cityName}, Maroc")
    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
    val intent = Intent(Intent.ACTION_VIEW, webUri)
    launchSafely(context, intent, "Impossible d'ouvrir Google Maps.")
  }

  private fun launchSafely(context: Context, intent: Intent, fallbackMsg: String) {
    try {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
    }
  }
}
