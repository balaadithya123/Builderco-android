package com.balaadithya123.app1.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object IntentActions {
    fun dialWorker(context: Context, phone: String) {
        if (phone == "911-demo") {
            Toast.makeText(context, "This is a demo profile — calling is disabled", Toast.LENGTH_SHORT).show()
            return
        }
        val clean = phone.filter { it.isDigit() }
        val number = if (clean.length == 10) "+91$clean" else "+$clean"
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Unable to open Phone Dialer", Toast.LENGTH_SHORT).show() }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        if (phone == "911-demo") {
            Toast.makeText(context, "This is a demo profile — WhatsApp is disabled", Toast.LENGTH_SHORT).show()
            return
        }
        val clean = phone.filter { it.isDigit() }
        val waNum = if (clean.length == 10) "91$clean" else clean
        val url = "https://wa.me/$waNum?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show() }
    }

    @SuppressLint("MissingPermission")
    suspend fun detectLocalityFromGps(context: Context): String? = withContext(Dispatchers.IO) {
        runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@runCatching null
            val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: return@runCatching null
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
            val addr = addresses?.firstOrNull()
            listOfNotNull(addr?.subLocality, addr?.locality).distinct().joinToString(", ").ifBlank { "" }
        }.getOrNull()
    }
}