package com.example.androidkotlinlab5v2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val image = intent.getStringExtra("image") ?: ""
        val price = intent.getDoubleExtra("price",0.0)


        setContent {
            ProductDetailsScreen(title, description, image,price)
        }
    }
}
@Composable
fun ProductDetailsScreen(title: String, desc: String, img: String,price:Double) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        AsyncImage(model = img, contentDescription = null, modifier = Modifier.fillMaxWidth().height(250.dp))
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Text(text = desc, style = MaterialTheme.typography.headlineMedium)
        Text(text = "$${price}", style = MaterialTheme.typography.headlineMedium)
    }
}