package com.gazetemansetleri.app.data

import java.util.Locale

data class NewspaperMetadata(
    val category: NewspaperCategory,
    val brandColorHex: Long
)

object NewspaperCatalog {
    private val metadataByKey = mapOf(
        "hurriyet" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFC62828L),
        "sabah" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF1565C0L),
        "sozcu" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFD32F2FL),
        "cumhuriyet" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFB71C1CL),
        "milliyet" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF0D47A1L),
        "turkiye" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF2E7D32L),
        "yeni-safak" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF00695CL),
        "karar" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF37474FL),
        "aksam" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFAD1457L),
        "takvim" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFE65100L),
        "posta" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFEF6C00L),
        "nefes" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF283593L),
        "turkgun" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFC62828L),
        "yeni-akit" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF33691EL),
        "milli-gazete" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF004D40L),
        "aydinlik" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFD84315L),
        "birgun" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF880E4FL),
        "evrensel" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF4A148CL),
        "dirilis-postasi" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF1B5E20L),
        "yeni-asya" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF0277BDL),
        "yenicag" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF1E3A8AL),
        "yenibirlik" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF455A64L),
        "yeni-birlik" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF455A64L),
        "milat" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF5D4037L),
        "korkusuz" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFFBF360CL),
        "daily-sabah" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF1A237EL),
        "hurriyet-daily-news" to NewspaperMetadata(NewspaperCategory.NATIONAL, 0xFF8E24AAL),
        "fanatik" to NewspaperMetadata(NewspaperCategory.SPORTS, 0xFF1E88E5L),
        "fotomac" to NewspaperMetadata(NewspaperCategory.SPORTS, 0xFF2E7D32L),
        "dunya" to NewspaperMetadata(NewspaperCategory.ECONOMY, 0xFF00838FL),
        "ekonomim" to NewspaperMetadata(NewspaperCategory.ECONOMY, 0xFF006064L)
    )

    private val fallbackColors = listOf(
        0xFF1E3A5FL,
        0xFF8B1E3FL,
        0xFF2E5A44L,
        0xFF5C3D2EL,
        0xFF3949ABL,
        0xFF6A1B9AL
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

    fun resolveMetadata(id: String, name: String): NewspaperMetadata {
        val normalizedId = normalizeSlug(id)
        val normalizedName = normalizeSlug(name)
        metadataByKey[normalizedId]?.let { return it }
        metadataByKey[normalizedName]?.let { return it }

        metadataByKey.entries.firstOrNull { (key, _) ->
            normalizedId.startsWith(key) || normalizedName.startsWith(key)
        }?.let { return it.value }

        val fallbackColor = fallbackColors[kotlin.math.abs(normalizedId.hashCode()) % fallbackColors.size]
        return NewspaperMetadata(NewspaperCategory.NATIONAL, fallbackColor)
    }
}
