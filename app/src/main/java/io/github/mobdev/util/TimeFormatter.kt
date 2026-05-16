package io.github.mobdev.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormatter {

    fun format(timestamp: String?): String {
        val unixTime = timestamp?.toLongOrNull() ?: return ""
        val millis = if (unixTime < 100000000000L) {
            unixTime * 1000L
        } else {
            unixTime
        }

        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
    }
}
