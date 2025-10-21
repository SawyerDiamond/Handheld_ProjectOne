package com.example.projectone.data

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Article>
)

data class Article(
    val source: Source,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?
)

data class Source(
    val id: String?,
    val name: String
)

data class SourcesResponse(
    val status: String,
    val sources: List<NewsSource>
)

data class NewsSource(
    val id: String,
    val name: String,
    val description: String,
    val url: String? = null,
    val category: String? = null,
    val language: String? = null,
    val country: String? = null
)
