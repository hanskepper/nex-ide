package com.nexide.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    private val displayFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    private val shortFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    fun nowIso(): String = isoFormat.format(Date())

    fun formatForDisplay(isoDate: String): String = try {
        val date = isoFormat.parse(isoDate) ?: return isoDate
        displayFormat.format(date)
    } catch (e: Exception) {
        isoDate
    }

    fun formatShort(isoDate: String): String = try {
        val date = isoFormat.parse(isoDate) ?: return isoDate
        shortFormat.format(date)
    } catch (e: Exception) {
        isoDate
    }

    fun timeAgo(isoDate: String): String = try {
        val date = isoFormat.parse(isoDate) ?: return isoDate
        val diff = System.currentTimeMillis() - date.time
        val seconds = TimeUnit.MILLISECONDS.toSeconds(diff)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        val days = TimeUnit.MILLISECONDS.toDays(diff)

        when {
            seconds < 60 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> formatShort(isoDate)
        }
    } catch (e: Exception) {
        isoDate
    }
}
