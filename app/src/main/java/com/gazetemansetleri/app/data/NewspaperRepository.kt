package com.gazetemansetleri.app.data

import android.content.Context
import coil.ImageLoader
import coil.annotation.ExperimentalCoilApi
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class NewspaperRepository(private val context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", MOBILE_USER_AGENT)
                .header("Accept-Language", "tr-TR,tr;q=0.9,en-US;q=0.8")
                .build()
            chain.proceed(request)
        }
        .build()

    val imageLoader: ImageLoader = ImageLoader.Builder(context.applicationContext)
        .okHttpClient(httpClient)
        .memoryCache {
            MemoryCache.Builder(context.applicationContext)
                .maxSizePercent(0.20)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.applicationContext.cacheDir.resolve(DISK_CACHE_DIR))
                .maxSizeBytes(80L * 1024L * 1024L)
                .build()
        }
        .crossfade(true)
        .build()

    suspend fun fetchAllNewspapers(): NewspaperFeedResult = withContext(Dispatchers.IO) {
        coroutineScope {
            val turkishDeferred = async { fetchTurkishNewspapers() }
            val foreignDeferred = async { fetchForeignNewspapers() }

            val turkish = turkishDeferred.await()
            val foreign = foreignDeferred.await()

            if (turkish.isEmpty() && foreign.isEmpty()) {
                throw IOException("Manşetler şu anda yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin.")
            }

            val dateBanner = turkish.firstOrNull { it.dateLabel.isNotBlank() }?.dateLabel
                ?: foreign.firstOrNull { it.dateLabel.isNotBlank() }?.dateLabel
                ?: ""

            pruneStaleCaches(
                allNewspapers = turkish + foreign,
                currentDateBanner = dateBanner
            )

            NewspaperFeedResult(
                turkish = turkish,
                foreign = foreign,
                dateBanner = dateBanner
            )
        }
    }

    private fun fetchTurkishNewspapers(): List<Newspaper> {
        val primary = runCatching {
            NewspaperHtmlParser.parseGazeteOku(downloadHtml(GAZETEOKU_URL))
        }.getOrNull()
        if (!primary.isNullOrEmpty()) return primary

        val secondary = runCatching {
            NewspaperHtmlParser.parseHaber7(downloadHtml(HABER7_URL))
        }.getOrNull()
        return secondary.orEmpty()
    }

    private suspend fun fetchForeignNewspapers(): List<Newspaper> = coroutineScope {
        val kioskoResults = KIOSKO_FEEDS.map { url ->
            async {
                runCatching {
                    NewspaperHtmlParser.parseKiosko(downloadHtml(url))
                }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten()

        val dedupedKiosko = LinkedHashMap<String, Newspaper>()
        for (paper in kioskoResults) {
            dedupedKiosko.putIfAbsent(paper.id, paper)
        }
        if (dedupedKiosko.isNotEmpty()) {
            return@coroutineScope prioritizeForeignPapers(dedupedKiosko.values.toList())
        }

        val fallbackResults = FRONTPAGES_FEEDS.map { (url, country) ->
            async {
                runCatching {
                    NewspaperHtmlParser.parseFrontPages(downloadHtml(url), country)
                }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten()

        val dedupedFallback = LinkedHashMap<String, Newspaper>()
        for (paper in fallbackResults) {
            dedupedFallback.putIfAbsent(paper.id, paper)
        }
        dedupedFallback.values.toList()
    }

    private fun prioritizeForeignPapers(list: List<Newspaper>): List<Newspaper> {
        val priorityOrder = listOf(
            "intl-newyork-times",
            "intl-wsj",
            "intl-washington-post",
            "intl-usa-today",
            "intl-the-independent",
            "intl-daily-telegraph",
            "intl-daily-mail",
            "intl-int-newyork-times",
            "intl-elpais",
            "intl-corriere-della-sera",
            "intl-die-welt",
            "intl-spiegel",
            "intl-parisien",
            "intl-l-equip",
            "intl-marca"
        )
        val priorityMap = priorityOrder.withIndex().associate { it.value to it.index }
        return list.sortedWith(
            compareBy(
                { priorityMap[it.id] ?: Int.MAX_VALUE },
                { it.name }
            )
        )
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun pruneStaleCaches(
        allNewspapers: List<Newspaper>,
        currentDateBanner: String
    ) {
        val activeUrls = buildSet {
            for (paper in allNewspapers) {
                if (paper.thumbnailUrl.isNotBlank()) add(paper.thumbnailUrl)
                if (paper.fullImageUrl.isNotBlank()) add(paper.fullImageUrl)
                if (paper.fallbackImageUrl.isNotBlank()) add(paper.fallbackImageUrl)
            }
        }

        val previousDate = prefs.getString(KEY_LAST_DATE, "").orEmpty()
        val previousUrls = prefs.getStringSet(KEY_ACTIVE_URLS, emptySet())?.toSet() ?: emptySet()

        val diskCache = imageLoader.diskCache
        val memoryCache = imageLoader.memoryCache

        // Day rolled over: clear old day's images completely
        if (previousDate.isNotBlank() && currentDateBanner.isNotBlank() && previousDate != currentDateBanner) {
            memoryCache?.clear()
            diskCache?.clear()
        } else {
            // Same day: remove any superseded or deleted front-page image URLs
            val staleUrls = previousUrls - activeUrls
            if (staleUrls.isNotEmpty()) {
                memoryCache?.clear()
                staleUrls.forEach { staleUrl ->
                    diskCache?.remove(staleUrl)
                }
            }
        }

        // Clean any stray temporary cache files outside the active Coil disk cache directory
        val activeCacheRoot = context.applicationContext.cacheDir
        activeCacheRoot.listFiles()?.forEach { entry ->
            if (entry.name != DISK_CACHE_DIR && entry.name != "http_cache") {
                entry.deleteRecursively()
            }
        }

        prefs.edit()
            .putString(KEY_LAST_DATE, currentDateBanner)
            .putStringSet(KEY_ACTIVE_URLS, activeUrls)
            .apply()
    }

    suspend fun resolveDetailImageUrl(detailPageUrl: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val html = downloadHtml(detailPageUrl)
            NewspaperHtmlParser.parseGazeteOkuOgImage(html)
        }.getOrNull()
    }

    private fun downloadHtml(url: String): String {
        val request = Request.Builder()
            .url(url)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} for $url")
            }
            val bytes = response.body?.bytes() ?: return ""
            return String(bytes, Charsets.UTF_8)
        }
    }

    companion object {
        private const val PREFS_NAME = "gazete_mansetleri_prefs"
        private const val KEY_LAST_DATE = "last_date_banner"
        private const val KEY_ACTIVE_URLS = "active_image_urls"
        private const val DISK_CACHE_DIR = "manset_image_cache"
        private const val GAZETEOKU_URL = "https://www.gazeteoku.com/gazeteler"
        private const val HABER7_URL = "https://www.haber7.com/gazete-mansetleri"
        private val KIOSKO_FEEDS = listOf(
            "https://en.kiosko.net/us/",
            "https://en.kiosko.net/uk/",
            "https://en.kiosko.net/eur/",
            "https://en.kiosko.net/de/",
            "https://en.kiosko.net/fr/"
        )
        private val FRONTPAGES_FEEDS = listOf(
            "https://www.frontpages.com/us-newspapers/" to "us",
            "https://www.frontpages.com/uk-newspapers/" to "uk"
        )
        private const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    }
}
