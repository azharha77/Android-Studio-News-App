package com.example.newsapp.ui.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun formatRelativeTime(dateString: String?): String {
        if (dateString.isNullOrEmpty()) return ""

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        
        return try {
            val date = sdf.parse(dateString) ?: return dateString.take(10)
            val now = System.currentTimeMillis()
            val diff = now - date.time
            
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24
            
            when {
                diff < 0 -> "Just now" // Future date?
                seconds < 60 -> "Just now"
                minutes < 60 -> "${minutes}m ago"
                hours < 24 -> "${hours}h ago"
                days == 1L -> "Yesterday"
                days < 7 -> "${days}d ago"
                else -> {
                    val outSdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    outSdf.format(date)
                }
            }
        } catch (_: Exception) {
            dateString.take(10)
        }
    }
}
