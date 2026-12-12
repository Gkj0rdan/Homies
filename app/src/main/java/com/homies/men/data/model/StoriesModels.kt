package com.homies.men.data.model

enum class StorySection(
    val title: String,
    val subtitle: String,
    val headerSubtitle: String
) {
    LATEST_NEWS(
        title = "Latest News",
        subtitle = "Key updates that matter to you.",
        headerSubtitle = "News, insights and updates for your life."
    ),
    FREE_COURSES(
        title = "Free Courses",
        subtitle = "Practical skills for a better life.",
        headerSubtitle = "Curated learning for career, finance & personal growth."
    ),
    INTERVIEWS(
        title = "Interviews",
        subtitle = "Real conversations with changemakers.",
        headerSubtitle = "Podcasts, expert talks, and real-life experiences."
    ),
    INSPIRATION(
        title = "Stories",
        subtitle = "Stories, ideas and support for men.",
        headerSubtitle = "Resilience, emotional well-being, and uplifting stories."
    )
}

data class FeaturedEditorialItem(
    val id: String,
    val categoryLabel: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val videoUrl: String? = null,
    val durationLabel: String? = null,
    val isVideo: Boolean = true
)

data class NewsArticle(
    val id: String,
    val category: String,
    val headline: String,
    val summary: String,
    val editorialBody: String,
    val thumbnailUrl: String,
    val publishedLabel: String,
    val readTimeMinutes: Int,
    val sourceName: String,
    val sourceUrl: String,
    val isHomiesSummary: Boolean = true
)

data class EditorialContentItem(
    val id: String,
    val section: StorySection,
    val categoryLabel: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val authorOrHost: String,
    val metaLabel: String,
    val videoUrl: String? = null,
    val externalUrl: String? = null,
    val isLocked: Boolean = false,
    val price: Double = 0.0
)

val NewsCategories = listOf(
    "All",
    "Politics",
    "Economy",
    "Technology",
    "Health",
    "Career",
    "Law & Justice",
    "Family",
    "Society",
    "Sports"
)
