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
        return ungroup(text, decimalSeparator)
    }

    private fun added(previous: String, now: String): String {
        val start = previous.commonPrefixWith(now).length
        val end = previous.substring(start).commonSuffixWith(now.substring(start)).length
        return now.substring(start, now.length - end)
    }

    private fun ungroup(text: String, decimalSeparator: Char): String {
        val commas = text.count { it == ',' }
        val points = text.count { it == '.' }
        return when {
            // Both signs: the last one is the point, the others group.
            commas > 0 && points > 0 -> {
                val point = maxOf(text.lastIndexOf(','), text.lastIndexOf('.'))
                text.substring(0, point).filterNot { it == ',' || it == '.' } +
                    "." + text.substring(point + 1)
            }
            commas > 1 -> text.replace(",", "")
            points > 1 -> text.replace(".", "")
            // One comma could be either, so the phone's language decides.
            commas == 1 -> text.replace(",", if (decimalSeparator == ',') "." else "")
            else -> text
        }
    }
}
