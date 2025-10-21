package com.example.projectone

import android.content.Context
import android.content.Intent
import android.location.Geocoder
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
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import java.util.*

class MapsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MapsScreen()
            }
        }
    }
}

@Composable
fun MapsScreen() {
    val context = LocalContext.current
    val newsApi = remember { NewsApi() }
    val geocoder = remember { Geocoder(context, Locale.getDefault()) }
    
    var selectedLocation by remember { mutableStateOf<LatLng?>(null) }
    var articles by remember { mutableStateOf<List<Article>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchTerm by remember { mutableStateOf("") }
    
    val sharedPrefs = context.getSharedPreferences("news_prefs", Context.MODE_PRIVATE)
    
    LaunchedEffect(Unit) {
        val savedLat = sharedPrefs.getFloat("selected_lat", Float.NaN)
        val savedLng = sharedPrefs.getFloat("selected_lng", Float.NaN)
        if (!savedLat.isNaN() && !savedLng.isNaN()) {
            selectedLocation = LatLng(savedLat.toDouble(), savedLng.toDouble())
        }
    }

    LaunchedEffect(selectedLocation) {
        selectedLocation?.let { location ->
            sharedPrefs.edit()
                .putFloat("selected_lat", location.latitude.toFloat())
                .putFloat("selected_lng", location.longitude.toFloat())
                .apply()
            
            try {
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (addresses?.isNotEmpty() == true) {
                    val address = addresses[0]
                    val locationName = when {
                        address.countryCode == "US" && address.adminArea != null -> address.adminArea
                        address.countryName != null -> address.countryName
                        else -> "Unknown Location"
                    }
                    searchTerm = locationName ?: "Unknown Location"
                    
                    isLoading = true
                    error = null
                    newsApi.searchEverything(
                        query = searchTerm,
                        searchIn = "title"
                    ) { result ->
                        isLoading = false
                        result.fold(
                            onSuccess = { response ->
                                articles = response.articles
                            },
                            onFailure = { throwable ->
                                error = throwable.message ?: "Unknown error occurred"
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                error = "Failed to get location name: ${e.message}"
            }
        }
    }

    val defaultLocation = LatLng(40.000, -76.0000)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(selectedLocation ?: defaultLocation, 5f)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Local News Map",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (searchTerm.isNotEmpty()) {
                Text(
                    text = "Results for: $searchTerm",
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            
            if (selectedLocation != null) {
                Button(
                    onClick = {
                        selectedLocation = null
                        articles = emptyList()
                        searchTerm = ""
                        error = null
                    }
                ) {
                    Text("Reset")
                }
            }
        }

        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            cameraPositionState = cameraPositionState,
            onMapLongClick = { latLng ->
                selectedLocation = latLng
            }
        ) {
            selectedLocation?.let { location ->
                Marker(
                    state = MarkerState(position = location),
                    title = if (searchTerm.isNotEmpty()) "News for $searchTerm" else "Selected Location"
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
            articles.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(articles) { article ->
                        LocalNewsItem(
                            article = article,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
            selectedLocation != null -> {
                Text(
                    text = "No news articles found for this location.",
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                Text(
                    text = "Long press on the map to select a location and view local news.",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun LocalNewsItem(article: Article, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp)
        ) {
            if (article.urlToImage != null) {
                AsyncImage(
                    model = article.urlToImage,
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = article.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Text(
                    text = article.source.name,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
