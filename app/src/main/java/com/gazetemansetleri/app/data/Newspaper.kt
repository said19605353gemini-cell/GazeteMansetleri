package com.gazetemansetleri.app.data

enum class NewspaperCategory(val label: String) {
    ALL("Tümü"),
    FAVORITES("Favoriler"),
    NATIONAL("Ulusal"),
    SPORTS("Spor"),
    ECONOMY("Ekonomi")
}

data class Newspaper(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val fullImageUrl: String,
    val fallbackImageUrl: String,
    val detailPageUrl: String,
    val dateLabel: String,
    val category: NewspaperCategory,
    val brandColorHex: Long
)

data class NewspaperFeedResult(
    val newspapers: List<Newspaper>,
    val dateBanner: String,
    val sourceName: String
)
