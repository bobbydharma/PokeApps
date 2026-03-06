package com.example.common.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun String.capitalizeFirst(): String {
    return this.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun extractIdFromUrl(url: String): Int {
    return url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
}