package com.gazetemansetleri.app.data

import java.util.Locale

object NewspaperCatalog {
    private val brandColorsByKey = mapOf(
        // Turkish newspapers
        "hurriyet" to 0xFFC62828L,
        "sabah" to 0xFF1565C0L,
        "sozcu" to 0xFFD32F2FL,
        "cumhuriyet" to 0xFFB71C1CL,
        "milliyet" to 0xFF0D47A1L,
        "turkiye" to 0xFF2E7D32L,
        "yeni-safak" to 0xFF00695CL,
        "karar" to 0xFF37474FL,
        "aksam" to 0xFFAD1457L,
        "takvim" to 0xFFE65100L,
        "posta" to 0xFFEF6C00L,
        "nefes" to 0xFF283593L,
        "turkgun" to 0xFFC62828L,
        "yeni-akit" to 0xFF33691EL,
        "milli-gazete" to 0xFF004D40L,
        "aydinlik" to 0xFFD84315L,
        "birgun" to 0xFF880E4FL,
        "evrensel" to 0xFF4A148CL,
        "dirilis-postasi" to 0xFF1B5E20L,
        "yeni-asya" to 0xFF0277BDL,
        "yenicag" to 0xFF1E3A8AL,
        "yenibirlik" to 0xFF455A64L,
        "yeni-birlik" to 0xFF455A64L,
        "milat" to 0xFF5D4037L,
        "korkusuz" to 0xFFBF360CL,
        "daily-sabah" to 0xFF1A237EL,
        "hurriyet-daily-news" to 0xFF8E24AAL,
        "fanatik" to 0xFF1E88E5L,
        "fotomac" to 0xFF2E7D32L,
        "dunya" to 0xFF00838FL,
        // Foreign newspapers
        "newyork-times" to 0xFF1F2937L,
        "int-newyork-times" to 0xFF1F2937L,
        "washington-post" to 0xFF263238L,
        "wsj" to 0xFF1A237EL,
        "usa-today" to 0xFF0284C7L,
        "latimes" to 0xFF334155L,
        "the-independent" to 0xFFB91C1CL,
        "daily-telegraph" to 0xFF0F3D6EL,
        "daily-mail" to 0xFF1D4ED8L,
        "daily-express" to 0xFF991B1BL,
        "die-welt" to 0xFF0369A1L,
        "spiegel" to 0xFFDC2626L,
        "tageszeitung" to 0xFF9F1239L,
        "elpais" to 0xFF0284C7L,
        "elmundo" to 0xFF1E40AFL,
        "marca" to 0xFFB91C1CL,
        "corriere-della-sera" to 0xFF0F766EL,
        "stampa" to 0xFF1D4ED8L,
        "parisien" to 0xFF0369A1L,
        "l-equip" to 0xFFDC2626L,
        "echos" to 0xFF374151L,
        "tribune" to 0xFF1E3A8AL
    )

    private val fallbackColors = listOf(
        0xFF1E3A5FL,
        0xFF8B1E3FL,
        0xFF2E5A44L,
        0xFF5C3D2EL,
        0xFF3949ABL,
        0xFF0F766EL
    )

    private val turkishMonths = mapOf(
        "01" to "Ocak",
        "02" to "Şubat",
        "03" to "Mart",
        "04" to "Nisan",
        "05" to "Mayıs",
        "06" to "Haziran",
        "07" to "Temmuz",
        "08" to "Ağustos",
        "09" to "Eylül",
        "10" to "Ekim",
        "11" to "Kasım",
        "12" to "Aralık"
    )

    fun normalizeSlug(raw: String): String {
        val mapped = buildString {
            for (ch in raw.lowercase(Locale.ROOT)) {
                when (ch) {
                    'ç' -> append('c')
                    'ğ' -> append('g')
                    'ı', 'İ', 'i' -> append('i')
                    'ö' -> append('o')
                    'ş' -> append('s')
                    'ü' -> append('u')
                    in 'a'..'z', in '0'..'9' -> append(ch)
                    else -> append('-')
                }
            }
        }
        return mapped
            .replace(Regex("-+"), "-")
            .trim('-')
            .removeSuffix("-gazetesi-manseti")
            .removeSuffix("-gazetesi")
            .removeSuffix("-manseti")
    }

    fun resolveBrandColor(id: String, name: String): Long {
        val normalizedId = normalizeSlug(id)
        val normalizedName = normalizeSlug(name)
        brandColorsByKey[normalizedId]?.let { return it }
        brandColorsByKey[normalizedName]?.let { return it }

        brandColorsByKey.entries.firstOrNull { (key, _) ->
            normalizedId.startsWith(key) || normalizedName.startsWith(key)
        }?.let { return it.value }

        return fallbackColors[kotlin.math.abs(normalizedId.hashCode()) % fallbackColors.size]
    }

    fun countryLabelTurkish(code: String): String {
        return when (code.lowercase(Locale.ROOT)) {
            "us" -> "ABD"
            "uk" -> "İngiltere"
            "de" -> "Almanya"
            "fr" -> "Fransa"
            "es" -> "İspanya"
            "it" -> "İtalya"
            "eur" -> "Avrupa"
            else -> "Dünya"
        }
    }

    fun formatTurkishDate(year: String, month: String, day: String): String {
        val monthName = turkishMonths[month.padStart(2, '0')] ?: return "$day.$month.$year"
        val cleanDay = day.padStart(2, '0')
        return "$cleanDay $monthName $year"
    }
}
