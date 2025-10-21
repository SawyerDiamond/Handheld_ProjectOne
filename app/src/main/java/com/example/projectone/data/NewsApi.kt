package com.example.projectone.data

import com.example.projectone.BuildConfig
import com.google.gson.Gson
import okhttp3.*
import java.io.IOException

class NewsApi {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val baseUrl = "https://newsapi.org/v2"
    private val apiKey = BuildConfig.NEWS_API_KEY

    fun getTopHeadlines(
        category: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
        callback: (Result<NewsResponse>) -> Unit
    ) {
        val url = HttpUrl.Builder()
            .scheme("https")
            .host("newsapi.org")
            .addPathSegment("v2")
            .addPathSegment("top-headlines")
            .addQueryParameter("apiKey", apiKey)
            .addQueryParameter("country", "us")
            .addQueryParameter("language", "en")
            .addQueryParameter("page", page.toString())
            .addQueryParameter("pageSize", pageSize.toString())
            .apply {
                if (category != null && category != "general") {
                    addQueryParameter("category", category.lowercase())
                }
            }
            .build()

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(Result.failure(e))
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val body = response.body?.string()
                    if (response.isSuccessful && body != null) {
                        val newsResponse = gson.fromJson(body, NewsResponse::class.java)
                        callback(Result.success(newsResponse))
                    } else {
                        callback(Result.failure(Exception("API Error: ${response.code}")))
                    }
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            }
        })
    }

    fun searchEverything(
        query: String,
        sources: String? = null,
        searchIn: String? = null,
        callback: (Result<NewsResponse>) -> Unit
    ) {
        val url = HttpUrl.Builder()
            .scheme("https")
            .host("newsapi.org")
            .addPathSegment("v2")
            .addPathSegment("everything")
            .addQueryParameter("apiKey", apiKey)
            .addQueryParameter("q", query)
            .addQueryParameter("language", "en")
            .addQueryParameter("sortBy", "publishedAt")
            .apply {
                if (sources != null) {
                    addQueryParameter("sources", sources)
                }
                if (searchIn != null) {
                    addQueryParameter("searchIn", searchIn)
                }
            }
            .build()

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(Result.failure(e))
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val body = response.body?.string()
                    if (response.isSuccessful && body != null) {
                        val newsResponse = gson.fromJson(body, NewsResponse::class.java)
                        callback(Result.success(newsResponse))
                    } else {
                        callback(Result.failure(Exception("API Error: ${response.code}")))
                    }
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            }
        })
    }

    fun getSources(
        category: String? = null,
        callback: (Result<SourcesResponse>) -> Unit
    ) {
        val url = HttpUrl.Builder()
            .scheme("https")
            .host("newsapi.org")
            .addPathSegment("v2")
            .addPathSegment("top-headlines")
            .addPathSegment("sources")
            .addQueryParameter("apiKey", apiKey)
            .addQueryParameter("language", "en")
            .apply {
                if (category != null && category != "general") {
                    addQueryParameter("category", category.lowercase())
                }
            }
            .build()

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(Result.failure(e))
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val body = response.body?.string()
                    if (response.isSuccessful && body != null) {
                        val sourcesResponse = gson.fromJson(body, SourcesResponse::class.java)
                        callback(Result.success(sourcesResponse))
                    } else {
                        callback(Result.failure(Exception("api error:${response.code}")))
                    }
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            }
        })
    }
}
