package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun String.toBanglaDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(BANGLA_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toBanglaString(): String = toString().toBanglaDigits()

fun Double.toBanglaDecimal(decimals: Int = 1): String {
    val pattern = if (decimals <= 0) "#,##0" else "#,##0.${"0".repeat(decimals)}"
    val formatted = DecimalFormat(pattern).format(this)
    return formatted.toBanglaDigits()
}

fun Double.formatTakaBn(): String {
    val formatted = DecimalFormat("#,##0").format(this)
    return "৳${formatted.toBanglaDigits()}"
}

fun Long.formatBanglaDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD"))
    return sdf.format(Date(this)).toBanglaDigits()
}

fun Long.formatBanglaDateTime(): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale("bn", "BD"))
    return sdf.format(Date(this)).toBanglaDigits()
}

fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
