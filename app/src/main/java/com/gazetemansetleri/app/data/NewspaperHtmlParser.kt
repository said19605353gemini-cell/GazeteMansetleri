package com.gazetemansetleri.app.data

object NewspaperHtmlParser {

    private val gazeteOkuCardRegex = Regex(
        pattern = """<a\s+[^>]*href="(https://www\.gazeteoku\.com/gazeteler/([^"#?]+))"([^>]*)>([\s\S]{0,1800}?)</a>""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val haber7CardRegex = Regex(
        pattern = """<a\s+[^>]*href="(/gazete-mansetleri/([^"#?]+))"([^>]*)>([\s\S]{0,1100}?)</a>""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val strongRegex = Regex("""<strong>([\s\S]*?)</strong>""", RegexOption.IGNORE_CASE)
    private val smallRegex = Regex("""<small>([\s\S]*?)</small>""", RegexOption.IGNORE_CASE)
    private val titleAttrRegex = Regex("""title="([^"]+)"""", RegexOption.IGNORE_CASE)
    private val altAttrRegex = Regex("""alt="([^"]+)"""", RegexOption.IGNORE_CASE)
    private val dataSrcRegex = Regex("""data-src="([^"]+)"""", RegexOption.IGNORE_CASE)
    private val srcRegex = Regex("""\bsrc="([^"]+)"""", RegexOption.IGNORE_CASE)
    private val dataSrcsetRegex = Regex("""data-srcset="([^"\s]+)""", RegexOption.IGNORE_CASE)
    private val haber7TitleDivRegex = Regex("""<div\s+class="title">([\s\S]*?)</div>""", RegexOption.IGNORE_CASE)
    private val haber7DateRegex = Regex("""(\d{2}\s+[^\s]+\s+\d{4})""")
    private val gazeteOkuCropPrefixRegex = Regex("""^(https://i\.gazeteoku\.com)/\d+/\d+/\d+(/storage/.*)$""")
    private val ogImageRegex1 = Regex("""<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val ogImageRegex2 = Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']""", RegexOption.IGNORE_CASE)
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private val numericEntityRegex = Regex("""&#(\d+);""")
    private val hexEntityRegex = Regex("""&#x([0-9a-fA-F]+);""")

    fun parseGazeteOku(html: String): List<Newspaper> {
        val result = mutableListOf<Newspaper>()
        val seenIds = mutableSetOf<String>()

        for (match in gazeteOkuCardRegex.findAll(html)) {
            val detailUrl = match.groupValues[1].trim()
            val rawSlug = match.groupValues[2].trim()
            val attrs = match.groupValues[3]
            val body = match.groupValues[4]

            val dataSrc = dataSrcRegex.find(body)?.groupValues?.get(1)?.trim()
            val src = srcRegex.find(body)?.groupValues?.get(1)?.trim()?.takeIf { !it.endsWith("blank.png") }
            val thumbnailUrl = dataSrc ?: src ?: continue
            if (!thumbnailUrl.contains("gazeteoku.com")) continue

            val srcsetUrl = dataSrcsetRegex.find(body)?.groupValues?.get(1)?.trim()
            val fullImageUrl = toGazeteOkuFullUrl(thumbnailUrl)
            val fallbackUrl = srcsetUrl ?: thumbnailUrl

            val rawName = titleAttrRegex.find(attrs)?.groupValues?.get(1)
                ?: altAttrRegex.find(body)?.groupValues?.get(1)
                ?: strongRegex.find(body)?.groupValues?.get(1)
                ?: rawSlug
            val cleanName = formatDisplayName(cleanText(rawName))
            if (cleanName.isBlank()) continue

            val dateLabel = smallRegex.find(body)?.groupValues?.get(1)?.let(::cleanText).orEmpty()
            val id = NewspaperCatalog.normalizeSlug(rawSlug)
            if (!seenIds.add(id)) continue

            val metadata = NewspaperCatalog.resolveMetadata(id, cleanName)
            result.add(
                Newspaper(
                    id = id,
                    name = cleanName,
                    thumbnailUrl = thumbnailUrl,
                    fullImageUrl = fullImageUrl,
                    fallbackImageUrl = fallbackUrl,
                    detailPageUrl = detailUrl,
                    dateLabel = dateLabel,
                    category = metadata.category,
                    brandColorHex = metadata.brandColorHex
                )
            )
        }
        return result
    }

    fun parseHaber7(html: String): List<Newspaper> {
        val result = mutableListOf<Newspaper>()
        val seenIds = mutableSetOf<String>()

        for (match in haber7CardRegex.findAll(html)) {
            val path = match.groupValues[1].trim()
            val rawSlug = match.groupValues[2].trim()
            val attrs = match.groupValues[3]
            val body = match.groupValues[4]

            val thumb = dataSrcRegex.find(body)?.groupValues?.get(1)?.trim()
                ?: srcRegex.find(body)?.groupValues?.get(1)?.trim()
                ?: continue
            if (!thumb.contains("haber7")) continue

            val rawName = titleAttrRegex.find(attrs)?.groupValues?.get(1)
                ?: haber7TitleDivRegex.find(body)?.groupValues?.get(1)
                ?: rawSlug
            val cleanName = formatDisplayName(cleanText(rawName))
            if (cleanName.isBlank()) continue

            val altText = altAttrRegex.find(body)?.groupValues?.get(1)?.let(::cleanText).orEmpty()
            val dateLabel = haber7DateRegex.find(altText)?.groupValues?.get(1).orEmpty()

            val fullImageUrl = thumb.replace("/small_", "/big_").replace("/medium_", "/big_")
            val fallbackUrl = thumb.replace("/small_", "/medium_")
            val id = NewspaperCatalog.normalizeSlug(rawSlug)
            if (!seenIds.add(id)) continue

            val metadata = NewspaperCatalog.resolveMetadata(id, cleanName)
            result.add(
                Newspaper(
                    id = id,
                    name = cleanName,
                    thumbnailUrl = thumb,
                    fullImageUrl = fullImageUrl,
                    fallbackImageUrl = fallbackUrl,
                    detailPageUrl = "https://www.haber7.com$path",
                    dateLabel = dateLabel,
                    category = metadata.category,
                    brandColorHex = metadata.brandColorHex
                )
            )
        }
        return result
    }

    fun parseGazeteOkuOgImage(html: String): String? {
        return ogImageRegex1.find(html)?.groupValues?.get(1)?.trim()
            ?: ogImageRegex2.find(html)?.groupValues?.get(1)?.trim()
    }

    fun toGazeteOkuFullUrl(url: String): String {
        return gazeteOkuCropPrefixRegex.replace(url, "$1$2")
    }

    private fun cleanText(raw: String): String {
        val noTags = htmlTagRegex.replace(raw, " ")
        return decodeHtmlEntities(noTags)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun formatDisplayName(name: String): String {
        // Keep well-cased names while converting all-caps headers nicely if needed
        return if (name.isNotEmpty() && name == name.uppercase() && name.length > 4) {
            name.lowercase(java.util.Locale("tr", "TR"))
                .split(" ")
                .joinToString(" ") { part ->
                    part.replaceFirstChar { ch -> ch.titlecase(java.util.Locale("tr", "TR")) }
                }
        } else {
            name
        }
    }

    fun decodeHtmlEntities(input: String): String {
        var out = input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&#39;", "'")
            .replace("&rsquo;", "'")
            .replace("&lsquo;", "'")
            .replace("&nbsp;", " ")
            .replace("&uuml;", "ü")
            .replace("&Uuml;", "Ü")
            .replace("&ouml;", "ö")
            .replace("&Ouml;", "Ö")
            .replace("&ccedil;", "ç")
            .replace("&Ccedil;", "Ç")
            .replace("&scedil;", "ş")
            .replace("&Scedil;", "Ş")
            .replace("&gbreve;", "ğ")
            .replace("&Gbreve;", "Ğ")
            .replace("&inodot;", "ı")
            .replace("&Idot;", "İ")

        out = numericEntityRegex.replace(out) { m ->
            m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
        }
        out = hexEntityRegex.replace(out) { m ->
            m.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: m.value
        }
        return out
    }
}
