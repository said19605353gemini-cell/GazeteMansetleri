package com.gazetemansetleri.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewspaperHtmlParserTest {

    @Test
    fun `parseGazeteOku extracts Turkish newspaper details`() {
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
            </div>
        """.trimIndent()

        val list = NewspaperHtmlParser.parseGazeteOku(sampleHtml)
        assertEquals(1, list.size)

        val hurriyet = list[0]
        assertEquals("tr-hurriyet", hurriyet.id)
        assertEquals("Hürriyet", hurriyet.name)
        assertEquals("05 Aralık 2026", hurriyet.dateLabel)
        assertEquals(NewspaperRegion.TURKISH, hurriyet.region)
        assertEquals(
            "https://i.gazeteoku.com/storage/files/images/2026/12/05/hurriyet-2026-12-05-x5t5.jpg",
            hurriyet.fullImageUrl
        )
    }

    @Test
    fun `parseHaber7 decodes Turkish HTML entities`() {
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
        assertEquals("tr-turkiye", item.id)
        assertEquals("Türkiye", item.name)
        assertEquals(NewspaperRegion.TURKISH, item.region)
        assertEquals(
            "https://i12.haber7.net/haber7/gazete/turkiye/big_051226_0800.jpg?051226_0800",
            item.fullImageUrl
        )
    }

    @Test
    fun `parseKiosko extracts foreign newspapers with 750px full image and Turkish country subtitle`() {
        val sampleHtml = """
            <li><a class="thcover" href="/us/np/newyork_times.html"><img src="//img.kiosko.net/2026/12/05/us/newyork_times.200.jpg" alt="New York Times" width="200" /></a></li>
            <li><a class="thcover" href="/es/np/elpais.html"><img src="//img.kiosko.net/2026/12/05/es/elpais.200.jpg" alt="El País" width="200" /></a></li>
        """.trimIndent()

        val list = NewspaperHtmlParser.parseKiosko(sampleHtml)
        assertEquals(2, list.size)

        val nyt = list[0]
        assertEquals("intl-newyork-times", nyt.id)
        assertEquals("New York Times", nyt.name)
        assertEquals("05 Aralık 2026", nyt.dateLabel)
        assertEquals("ABD • 05 Aralık 2026", nyt.subtitle)
        assertEquals(NewspaperRegion.FOREIGN, nyt.region)
        assertEquals("https://img.kiosko.net/2026/12/05/us/newyork_times.750.jpg", nyt.fullImageUrl)

        val elPais = list[1]
        assertEquals("İspanya • 05 Aralık 2026", elPais.subtitle)
    }

    @Test
    fun `parseFrontPages extracts fallback foreign newspaper`() {
        val sampleHtml = """
            <a href="/the-guardian/" data-date="2026-12-05" class="thumb thumb-1"><img src="/t/2026/12/05/the-guardian-0100.webp" srcset="/t/2026/12/05/the-guardian-0100@2x.webp 2x" alt=""><div class="thumb-plate"><div class="thumb-text"><span class="thumb-title">The Guardian</span></div></div></a>
        """.trimIndent()

        val list = NewspaperHtmlParser.parseFrontPages(sampleHtml, "uk")
        assertEquals(1, list.size)
        assertEquals("The Guardian", list[0].name)
        assertEquals("İngiltere • 05 Aralık 2026", list[0].subtitle)
        assertEquals("https://www.frontpages.com/t/2026/12/05/the-guardian-0100@2x.webp", list[0].fullImageUrl)
    }

    @Test
    fun `parseGazeteOkuOgImage extracts og image metadata`() {
        val html = """<meta property="og:image" content="https://i.gazeteoku.com/storage/files/images/2026/12/05/sabah.jpg"/>"""
        val og = NewspaperHtmlParser.parseGazeteOkuOgImage(html)
        assertTrue(og == "https://i.gazeteoku.com/storage/files/images/2026/12/05/sabah.jpg")
    }
}
