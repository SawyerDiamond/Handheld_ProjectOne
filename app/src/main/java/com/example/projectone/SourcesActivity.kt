package com.example.projectone

import android.annotation.SuppressLint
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var selectedCategory by remember { mutableStateOf("General") }
    var expanded by remember { mutableStateOf(false) }

    val categories = listOf("General", "Politics", "Tech", "Entertainment", "Sports")

    val fakeSources = listOf(
        NewsSource("ABC ", "News Description 1"),
        NewsSource("BBC", "News Description 2"),
        NewsSource("CNN", "News Description 3"),
        NewsSource("New York Times", "News Description 4"),
        NewsSource("WaPo", "News Description 5")
    )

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
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { /* source selection skip btn */ },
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
            
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(fakeSources) { source ->
                    SourceItem(source = source, onClick = { /* Will navigate to articles */ })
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
            Text(
                text = source.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class NewsSource(
    val name: String,
    val description: String
)