package com.gazetemansetleri.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewspaperHtmlParserTest {

    @Test
    fun `parseGazeteOku extracts newspaper name, date, thumbnail and full image url`() {
        val sampleHtml = """
            <div class="col-12 col-md-6">
                <a href="https://www.gazeteoku.com/gazeteler/hurriyet-gazetesi-manseti" title="Hürriyet">
                    <strong>HÜRRİYET</strong>
                    <small>05 Aralık 2026</small>
                    <img src="https://s.gazeteoku.com/assets/web/files/blank.png"
                         data-src="https://i.gazeteoku.com/3/230/336/storage/files/images/2026/12/05/hurriyet-2026-12-05-x5t5.jpg"
                         data-srcset="https://i.gazeteoku.com/3/460/772/storage/files/images/2026/12/05/hurriyet-2026-12-05-x5t5.jpg 2x"
                         alt="Hürriyet" />
                </a>
                <a href="https://www.gazeteoku.com/gazeteler/fanatik-gazetesi-manseti" title="Fanatik">
                    <strong>FANATİK</strong>
                    <small>05 Aralık 2026</small>
                    <img src="https://s.gazeteoku.com/assets/web/files/blank.png"
                         data-src="https://i.gazeteoku.com/3/230/336/storage/files/images/2026/12/05/fanatik-2026-12-05-flxm.jpg"
                         alt="Fanatik" />
                </a>
            </div>
        """.trimIndent()

        val list = NewspaperHtmlParser.parseGazeteOku(sampleHtml)
        assertEquals(2, list.size)

        val hurriyet = list[0]
        assertEquals("hurriyet", hurriyet.id)
        assertEquals("Hürriyet", hurriyet.name)
        assertEquals("05 Aralık 2026", hurriyet.dateLabel)
        assertEquals(
            "https://i.gazeteoku.com/storage/files/images/2026/12/05/hurriyet-2026-12-05-x5t5.jpg",
            hurriyet.fullImageUrl
        )
        assertEquals(
            "https://i.gazeteoku.com/3/460/772/storage/files/images/2026/12/05/hurriyet-2026-12-05-x5t5.jpg",
            hurriyet.fallbackImageUrl
        )
        assertEquals(NewspaperCategory.NATIONAL, hurriyet.category)

        val fanatik = list[1]
        assertEquals("fanatik", fanatik.id)
        assertEquals(NewspaperCategory.SPORTS, fanatik.category)
    }

    @Test
    fun `parseHaber7 decodes Turkish HTML entities and maps big image`() {
        val sampleHtml = """
            <div class="newspaper-content">
                <a href="/gazete-mansetleri/turkiye" title="T&uuml;rkiye" class="newspaper-content-item">
                    <span class="image">
                        <img class="lazy" data-src="https://i12.haber7.net/haber7/gazete/turkiye/small_051226_0800.jpg?051226_0800" alt="05 Aralık 2026 Türkiye Gazetesi Manşetleri">
                    </span>
                    <div class="title">T&uuml;rkiye</div>
                </a>
            </div>
        """.trimIndent()

        val list = NewspaperHtmlParser.parseHaber7(sampleHtml)
        assertEquals(1, list.size)
        val item = list[0]
        assertEquals("turkiye", item.id)
        assertEquals("Türkiye", item.name)
        assertEquals("05 Aralık 2026", item.dateLabel)
        assertEquals(
            "https://i12.haber7.net/haber7/gazete/turkiye/big_051226_0800.jpg?051226_0800",
            item.fullImageUrl
        )
    }

    @Test
    fun `parseGazeteOkuOgImage extracts og image metadata`() {
        val html = """<meta property="og:image" content="https://i.gazeteoku.com/storage/files/images/2026/12/05/sabah.jpg"/>"""
        val og = NewspaperHtmlParser.parseGazeteOkuOgImage(html)
        assertTrue(og == "https://i.gazeteoku.com/storage/files/images/2026/12/05/sabah.jpg")
    }
}
