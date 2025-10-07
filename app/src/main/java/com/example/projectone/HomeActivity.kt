package com.example.projectone

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                HomeScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var searchTerm by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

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
        OutlinedTextField(
            value = searchTerm,
            onValueChange = {
                searchTerm = it
                showError = false
            },
            label = { Text("Search Term") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            isError = showError
        )

        if (showError) {
            Text(
                text = "Search term cannot be empty",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = {
                if (searchTerm.trim().isEmpty()) {
                    showError = true
                } else {
                    val intent = Intent(context, SourcesActivity::class.java)
                    intent.putExtra("SEARCH_TERM", searchTerm)
                    context.startActivity(intent)
                }
            },
            enabled = searchTerm.trim().isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("Search")
        }

        Spacer(Modifier.weight(1f))


        Text(
            text = "Other Options",
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Button(
            onClick = { /* Nav button towards map */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text("View Map")
        }

        Button(
            onClick = { /* Nav to the top headlines view */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Top Headlines")
        }
    }
}