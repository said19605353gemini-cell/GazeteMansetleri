package com.gazetemansetleri.app.data

enum class NewspaperRegion(val label: String) {
    TURKISH("Türkçe"),
    FOREIGN("Yabancı")
}

data class Newspaper(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val fullImageUrl: String,
    val fallbackImageUrl: String,
    val detailPageUrl: String,
    val dateLabel: String,
    val subtitle: String,
    val region: NewspaperRegion,
    val brandColorHex: Long
)

data class NewspaperFeedResult(
    val turkish: List<Newspaper>,
    val foreign: List<Newspaper>,
    val dateBanner: String
)
