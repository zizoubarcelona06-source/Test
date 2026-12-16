package com.example.core.util

import com.example.data.local.entity.CurrencyRateEntity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyAndWordsHelper {

    private val intFmt = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val decFmt = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    val defaultCurrencies: List<CurrencyRateEntity> = listOf(
        CurrencyRateEntity("DZD", "الدينار الجزائري", "د.ج", 1.0, "العملة الأساسية الوطنية", "2026-12-16"),
        CurrencyRateEntity("CTS", "السنتيم الجزائري", "سنتيم", 0.01, "1 د.ج = 100 سنتيم", "2026-12-16"),
        CurrencyRateEntity("EUR", "اليورو الأوروبي", "€", 145.0, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("USD", "الدولار الأمريكي", "$", 134.0, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("SAR", "الريال السعودي", "ر.س", 35.7, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("AED", "الدرهم الإماراتي", "د.إ", 36.5, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("MAD", "الدرهم المغربي", "د.م", 13.4, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("TND", "الدينار التونسي", "د.ت", 43.2, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("GBP", "الجنيه الإسترليني", "£", 171.0, "سعر مرجعي", "2026-12-16"),
        CurrencyRateEntity("TRY", "الليرة التركية", "₺", 3.9, "سعر مرجعي", "2026-12-16")
    )

    fun isCentimeSymbol(currency: String): Boolean {
        val c = currency.trim().uppercase(Locale.US)
        return c == "CTS" || c == "CENTIME" || c == "CENTIMES" || currency.contains("سنتيم")
    }

    fun isDinarSymbol(currency: String): Boolean {
        val c = currency.trim().uppercase(Locale.US)
        return c == "DZD" || c == "DA" || currency.contains("د.ج") || currency.contains("دينار")
    }

    fun dinarsToCentimes(dinars: Double): Long = (dinars * 100.0).roundToLong()

    fun centimesToDinars(centimes: Long): Double = centimes / 100.0

    fun convertAmount(
        amount: Double,
        fromCurrency: String,
        toCurrency: String,
        rates: List<CurrencyRateEntity>
    ): Double {
        if (fromCurrency.equals(toCurrency, ignoreCase = true)) return amount
        val fromRate = resolveRateToDzd(fromCurrency, rates)
        val toRate = resolveRateToDzd(toCurrency, rates)
        if (toRate <= 0.0) return amount
        return (amount * fromRate) / toRate
    }

    fun resolveRateToDzd(currencyOrCode: String, rates: List<CurrencyRateEntity>): Double {
        if (isDinarSymbol(currencyOrCode)) return 1.0
        if (isCentimeSymbol(currencyOrCode)) return 0.01
        val found = rates.firstOrNull {
            it.code.equals(currencyOrCode.trim(), ignoreCase = true) ||
                it.symbol.equals(currencyOrCode.trim(), ignoreCase = true)
        }
        if (found != null && found.rateToDzd > 0.0) return found.rateToDzd
        val fallback = defaultCurrencies.firstOrNull {
            it.code.equals(currencyOrCode.trim(), ignoreCase = true) ||
                it.symbol.equals(currencyOrCode.trim(), ignoreCase = true)
        }
        return fallback?.rateToDzd ?: 1.0
    }

    fun formatMoneyExplicit(amount: Double, currency: String = "د.ج"): String {
        val clean = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return if (isCentimeSymbol(currency)) {
            "$sign${intFmt.format(clean.roundToLong())} سنتيم"
        } else if (isDinarSymbol(currency)) {
            val totalCentimes = (clean * 100.0).roundToLong()
            val dinars = totalCentimes / 100L
            val centimes = (totalCentimes % 100L).toInt()
            if (centimes > 0) {
                "$sign${intFmt.format(dinars)} د.ج و ${centimes} سنتيم"
            } else {
                "$sign${intFmt.format(dinars)} د.ج"
            }
        } else {
            "$sign${decFmt.format(clean)} $currency"
        }
    }

    fun amountToArabicWords(amount: Double, currency: String = "د.ج"): String {
        val absVal = abs(amount)
        val totalSubunits = (absVal * 100.0).roundToLong()
        val whole = totalSubunits / 100L
        val cents = (totalSubunits % 100L).toInt()

        val (mainUnit, subUnit) = when {
            isCentimeSymbol(currency) -> "سنتيماً" to ""
            isDinarSymbol(currency) -> "ديناراً جزائرياً" to "سنتيماً"
            currency.contains("€") || currency.equals("EUR", true) -> "يورو" to "سنت"
            currency.contains("$") || currency.equals("USD", true) -> "دولاراً أمريكياً" to "سنت"
            currency.contains("ر.س") || currency.equals("SAR", true) -> "ريالاً سعودياً" to "هللة"
            currency.contains("د.م") || currency.equals("MAD", true) -> "درهماً مغربياً" to "سنتيماً"
            currency.contains("د.ت") || currency.equals("TND", true) -> "ديناراً تونسياً" to "مليماً"
            else -> currency to "جزء"
        }

        if (isCentimeSymbol(currency)) {
            val cWhole = absVal.roundToLong()
            return "${numberToArabic(cWhole)} سنتيم جزائري"
        }

        val prefix = if (amount < 0) "سالب " else ""
        val wholeWords = numberToArabic(whole)
        return if (cents > 0 && subUnit.isNotEmpty()) {
            "$prefix$wholeWords $mainUnit و ${numberToArabic(cents.toLong())} $subUnit فقط"
        } else {
            "$prefix$wholeWords $mainUnit فقط"
        }
    }

    private val ones = arrayOf(
        "", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة",
        "عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر",
        "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر"
    )
    private val tens = arrayOf(
        "", "", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"
    )
    private val hundreds = arrayOf(
        "", "مائة", "مائتان", "ثلاثمائة", "أربعمائة", "خمسمائة",
        "ستمائة", "سبعمائة", "ثمانمائة", "تسعمائة"
    )

    fun numberToArabic(n: Long): String {
        if (n == 0L) return "صفر"
        if (n < 0L) return "سالب ${numberToArabic(-n)}"

        val parts = mutableListOf<String>()
        val billions = n / 1_000_000_000L
        val millions = (n % 1_000_000_000L) / 1_000_000L
        val thousands = (n % 1_000_000L) / 1_000L
        val rem = (n % 1_000L).toInt()

        if (billions > 0) {
            parts.add(
                when (billions) {
                    1L -> "مليار"
                    2L -> "ملياران"
                    in 3L..10L -> "${convertUnderThousand(billions.toInt())} مليارات"
                    else -> "${convertUnderThousand(billions.toInt())} مليار"
                }
            )
        }
        if (millions > 0) {
            parts.add(
                when (millions) {
                    1L -> "مليون"
                    2L -> "مليونان"
                    in 3L..10L -> "${convertUnderThousand(millions.toInt())} ملايين"
                    else -> "${convertUnderThousand(millions.toInt())} مليون"
                }
            )
        }
        if (thousands > 0) {
            parts.add(
                when (thousands) {
                    1L -> "ألف"
                    2L -> "ألفان"
                    in 3L..10L -> "${convertUnderThousand(thousands.toInt())} آلاف"
                    else -> "${convertUnderThousand(thousands.toInt())} ألف"
                }
            )
        }
        if (rem > 0) {
            parts.add(convertUnderThousand(rem))
        }
        return parts.joinToString(" و ")
    }

    private fun convertUnderThousand(num: Int): String {
        if (num == 0) return ""
        val h = num / 100
        val rest = num % 100
        val chunks = mutableListOf<String>()
        if (h > 0) chunks.add(hundreds[h])
        if (rest > 0) {
            if (rest < 20) {
                chunks.add(ones[rest])
            } else {
                val u = rest % 10
                val t = rest / 10
                if (u > 0) {
                    chunks.add("${ones[u]} و ${tens[t]}")
                } else {
                    chunks.add(tens[t])
                }
            }
        }
        return chunks.joinToString(" و ")
    }
}
