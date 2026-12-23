package com.rejowan.numberconverter.util

import java.text.DecimalFormatSymbols

/**
 * What an input field shows after an edit. Nothing is thrown away: a character that is not
 * part of a number stays, so that the person is told about it. The app writes numbers with
 * a point and no grouping.
 */
object NumberInput {

    fun read(
        previous: String,
        now: String,
        decimalSeparator: Char = DecimalFormatSymbols.getInstance().decimalSeparator
    ): String {
        val text = now.trim().replace('\u2212', '-')
        val added = added(previous, now)
        // A typed comma means the point. A pasted number may be grouped.
        if (added.length <= 1) return text.replace(',', '.')
        if (added.none { it == ',' || it == '.' }) return text
        // Signs that were already there are left alone.
        if (kept(previous, now).any { it == ',' || it == '.' }) return text
        return ungroup(text, decimalSeparator)
    }

    private fun added(previous: String, now: String): String = now.substring(addedRange(previous, now))

    private fun kept(previous: String, now: String): String = now.removeRange(addedRange(previous, now))

    private fun addedRange(previous: String, now: String): IntRange {
        val start = previous.commonPrefixWith(now).length
        val end = previous.substring(start).commonSuffixWith(now.substring(start)).length
        return start until now.length - end
    }

    /** Whether [sign] stands between groups of digits, as in 1,234,567 or 12,34,567. */
    private fun groups(whole: String, sign: Char): Boolean {
        val parts = whole.removePrefix("-").split(sign)
        return parts.first().length in 1..3 &&
            parts.drop(1).all { it.length in 2..3 } &&
            parts.last().length == 3
    }

    private fun ungroup(text: String, decimalSeparator: Char): String {
        val commas = text.count { it == ',' }
        val points = text.count { it == '.' }
        return when {
            // Both signs: the last one is the point, the others group.
            commas > 0 && points > 0 -> {
                val point = maxOf(text.lastIndexOf(','), text.lastIndexOf('.'))
                val grouping = if (text[point] == '.') ',' else '.'
                val whole = text.substring(0, point)
                if (text[point] in whole || !groups(whole, grouping)) text
                else whole.filterNot { it == grouping } + "." + text.substring(point + 1)
            }
            commas > 1 -> if (groups(text, ',')) text.replace(",", "") else text
            points > 1 -> if (groups(text, '.')) text.replace(".", "") else text
            // One comma could be either when three digits follow it, so the phone's language decides.
            commas == 1 ->
                if (decimalSeparator != ',' && groups(text, ',')) text.replace(",", "")
                else text.replace(',', '.')
            else -> text
        }
    }
}
