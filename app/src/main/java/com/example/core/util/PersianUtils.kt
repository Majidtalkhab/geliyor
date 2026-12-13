package com.example.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun formatPersianPrice(toman: Long): String {
    if (toman <= 0L) return "رایگان"
    val formatted = String.format(Locale.US, "%,d", toman)
    return "${formatted.toPersianDigits()} تومان"
}

fun formatPersianTime(hour: Int, minute: Int): String {
    val h = hour.toString().padStart(2, '0').toPersianDigits()
    val m = minute.toString().padStart(2, '0').toPersianDigits()
    return "$h:$m"
}

fun formatFortuneTimestamp(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: Date()
    val formatter = SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.US)
    return formatter.format(date).toPersianDigits()
}

fun todayDateKey(): String {
    val cal = Calendar.getInstance()
    return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
}

fun shareFortuneText(context: Context, title: String, cards: List<String>, summary: String) {
    val body = buildString {
        appendLine("✨ گلیور | دنیای فال و آگاهی")
        appendLine("🔮 $title")
        if (cards.isNotEmpty()) {
            appendLine("🃏 کارت‌های انتخاب‌شده: ${cards.joinToString("، ")}")
        }
        appendLine()
        appendLine(summary)
        appendLine()
        append("مشاهده در گلیور: https://geliyor.ir/")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "نتیجه فال گلیور")
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری نتیجه فال"))
}

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}

fun isAllowedInAppUrl(url: String): Boolean {
    val host = runCatching { Uri.parse(url).host?.lowercase(Locale.ROOT) }.getOrNull() ?: return false
    return host == "geliyor.ir" || host.endsWith(".geliyor.ir") ||
        host == "marjancard.ir" || host.endsWith(".marjancard.ir")
}
