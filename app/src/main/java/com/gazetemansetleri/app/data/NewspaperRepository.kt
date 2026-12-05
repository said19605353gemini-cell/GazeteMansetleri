package com.gazetemansetleri.app.data

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class NewspaperRepository(context: Context) {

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
                .maxSizePercent(0.25)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.applicationContext.cacheDir.resolve("manset_image_cache"))
                .maxSizeBytes(150L * 1024L * 1024L)
                .build()
        }
        .crossfade(true)
        .build()

    suspend fun fetchNewspapers(): NewspaperFeedResult = withContext(Dispatchers.IO) {
        val primary = runCatching {
            val html = downloadHtml(GAZETEOKU_URL)
            NewspaperHtmlParser.parseGazeteOku(html)
        }.getOrNull()

        if (!primary.isNullOrEmpty()) {
            val dateBanner = primary.firstOrNull { it.dateLabel.isNotBlank() }?.dateLabel.orEmpty()
            return@withContext NewspaperFeedResult(
                newspapers = primary,
                dateBanner = dateBanner,
                sourceName = "Gazeteoku"
            )
        }

        val secondary = runCatching {
            val html = downloadHtml(HABER7_URL)
            NewspaperHtmlParser.parseHaber7(html)
        }.getOrNull()

        if (!secondary.isNullOrEmpty()) {
            val dateBanner = secondary.firstOrNull { it.dateLabel.isNotBlank() }?.dateLabel.orEmpty()
            return@withContext NewspaperFeedResult(
                newspapers = secondary,
                dateBanner = dateBanner,
                sourceName = "Haber7"
            )
        }

        throw IOException("Manşetler şu anda yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin.")
    }

    suspend fun resolveDetailImageUrl(detailPageUrl: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val html = downloadHtml(detailPageUrl)
            NewspaperHtmlParser.parseGazeteOkuOgImage(html)
        }.getOrNull()
    }

    fun getFavoriteIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
    }

    fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    fun isButtonsOnlyMode(): Boolean {
        return prefs.getBoolean(KEY_BUTTONS_ONLY, false)
    }

    fun saveButtonsOnlyMode(buttonsOnly: Boolean) {
        prefs.edit().putBoolean(KEY_BUTTONS_ONLY, buttonsOnly).apply()
    }

    private fun downloadHtml(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} for $url")
            }
            return response.body?.string().orEmpty()
        }
    }

    companion object {
        private const val PREFS_NAME = "gazete_mansetleri_prefs"
        private const val KEY_FAVORITES = "favorite_newspaper_ids"
        private const val KEY_BUTTONS_ONLY = "buttons_only_mode"
        private const val GAZETEOKU_URL = "https://www.gazeteoku.com/gazeteler"
        private const val HABER7_URL = "https://www.haber7.com/gazete-mansetleri"
        private const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    }
}
