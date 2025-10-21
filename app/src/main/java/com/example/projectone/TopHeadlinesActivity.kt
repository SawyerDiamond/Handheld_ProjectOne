package com.example.projectone

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectone.data.Article
import com.example.projectone.data.NewsApi
import kotlin.math.min

class TopHeadlinesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TopHeadlinesScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopHeadlinesScreen() {
    val context = LocalContext.current
    val newsApi = remember { NewsApi() }
    
    var selectedCategory by remember { mutableStateOf("general") }
    var expanded by remember { mutableStateOf(false) }
    var articles by remember { mutableStateOf<List<Article>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var currentPage by remember { mutableStateOf(1) }
    var totalResults by remember { mutableStateOf(0) }
    
    val categories = listOf("general", "business", "entertainment", "health", "science", "sports", "technology")
    val maxPages = if (totalResults > 0) min(5, (totalResults + 19) / 20) else 1

    val sharedPrefs = context.getSharedPreferences("news_prefs", Context.MODE_PRIVATE)
    
    LaunchedEffect(Unit) {
        val savedCategory = sharedPrefs.getString("top_headlines_category", "general") ?: "general"
        selectedCategory = savedCategory
    }

    fun loadHeadlines(category: String, page: Int) {
        isLoading = true
        error = null
        newsApi.getTopHeadlines(
            category = if (category == "general") null else category,
            page = page
        ) { result ->
            isLoading = false
            result.fold(
                onSuccess = { response ->
                    articles = response.articles
                    totalResults = response.totalResults
                },
                onFailure = { throwable ->
                    error = throwable.message ?: "Unknown error occurred"
                }
            )
        }
    }

    LaunchedEffect(selectedCategory) {
        currentPage = 1
        loadHeadlines(selectedCategory, currentPage)
        sharedPrefs.edit().putString("top_headlines_category", selectedCategory).apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Top Headlines",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 48.dp, bottom = 16.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            OutlinedTextField(
                value = selectedCategory.replaceFirstChar { it.uppercase() },
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.replaceFirstChar { it.uppercase() }) },
                        onClick = {
                            selectedCategory = category
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (currentPage > 1) {
                        currentPage--
                        loadHeadlines(selectedCategory, currentPage)
                    }
                },
                enabled = currentPage > 1 && !isLoading
            ) {
                Text("Previous")
            }

            Text(
                text = if (totalResults > 0) "Page $currentPage of $maxPages" else "Page $currentPage",
                fontSize = 16.sp
            )

            Button(
                onClick = {
                    currentPage++
                    loadHeadlines(selectedCategory, currentPage)
                },
                enabled = (totalResults == 0 || currentPage < maxPages) && !isLoading
            ) {
                Text("Next")
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            error != null -> {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                LazyColumn {
                    items(articles) { article ->
                        ArticleItem(
                            article = article,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleItem(article: Article, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (article.urlToImage != null) {
                AsyncImage(
                    model = article.urlToImage,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Text(
                text = article.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = article.source.name,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            if (article.description != null) {
                Text(
                    text = article.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
