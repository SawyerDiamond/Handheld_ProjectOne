package com.example.projectone

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectone.data.NewsApi
import com.example.projectone.data.NewsSource

class SourcesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val searchTerm = intent.getStringExtra("SEARCH_TERM") ?: ""

        setContent {
            MaterialTheme {
                SourcesScreen(searchTerm = searchTerm)
            }
        }
    }
}

@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesScreen(searchTerm: String) {
    val context = LocalContext.current
    val newsApi = remember { NewsApi() }
    
    var selectedCategory by remember { mutableStateOf("general") }
    var expanded by remember { mutableStateOf(false) }
    var sources by remember { mutableStateOf<List<NewsSource>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val categories = listOf("general", "business", "entertainment", "health", "science", "sports", "technology")

    fun loadSources(category: String) {
        isLoading = true
        error = null
        newsApi.getSources(
            category = if (category == "general") null else category
        ) { result ->
            isLoading = false
            result.fold(
                onSuccess = { response ->
                    sources = response.sources
                },
                onFailure = { throwable ->
                    error = throwable.message ?: "Unknown error occurred"
                }
            )
        }
    }

    LaunchedEffect(selectedCategory) {
        loadSources(selectedCategory)
    }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Android News",
                fontSize = 28.sp,
                modifier = Modifier.padding(top = 48.dp, bottom = 8.dp)
            )
            Text(
                text = "Search for: '$searchTerm'",
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Button(
                onClick = {
                    val intent = Intent(context, ResultsActivity::class.java)
                    intent.putExtra("SEARCH_TERM", searchTerm)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("Skip Source Selection")
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.color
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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sources) { source ->
                            SourceItem(
                                source = source,
                                onClick = {
                                    val intent = Intent(context, ResultsActivity::class.java)
                                    intent.putExtra("SEARCH_TERM", "$searchTerm ${selectedCategory}")
                                    intent.putExtra("SOURCE_NAME", source.name)
                                    intent.putExtra("SOURCE_ID", source.id)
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
fun SourceItem(source: NewsSource, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = source.name,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}