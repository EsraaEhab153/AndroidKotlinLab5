package com.example.androidkotlinlab5v2

import android.Manifest
import android.R.attr.onClick
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.platform.LocalContext
import coil.request.CachePolicy
import coil.request.ImageRequest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val productListState = mutableStateOf<List<Product>>(emptyList())
        val db = AppDatabase.getInstance(this)
        val dao = db.productDao()


        lifecycleScope.launch(Dispatchers.IO) @androidx.annotation.RequiresPermission(android.Manifest.permission.ACCESS_NETWORK_STATE) {
            if (isNetworkAvailable(this@MainActivity)) {
                try {
                    val response = RetrofitClient.api.getProducts()
                    dao.insertProducts(response.products)
                    withContext(Dispatchers.Main) {
                        productListState.value = response.products
                    }
                } catch (e: Exception) { e.printStackTrace() }
            } else {
                val localData = dao.getAllStoredProducts()
                withContext(Dispatchers.Main) {
                    productListState.value = localData
                }
            }
        }

        setContent {
            ProductList(products = productListState.value) { selectedProduct ->
                val intent = Intent(this, DetailsActivity::class.java).apply {
                    putExtra("title", selectedProduct.title)
                    putExtra("description", selectedProduct.description)
                    putExtra("image", selectedProduct.thumbnail)
                    putExtra("price", selectedProduct.price)
                }
                startActivity(intent)
            }
        }
    }
}
@RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
fun isNetworkAvailable(context: Context): Boolean {

    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

    return when {
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
        else -> false
    }
}

@Composable
fun ProductList(products: List<Product>,onProductClick: (Product) -> Unit) {
    LazyColumn (
        modifier=Modifier.fillMaxSize(),
        contentPadding= PaddingValues(top = 30.dp, start = 10.dp, end = 10.dp, bottom = 10.dp)
    ){
        items(products) { product ->
            ProductItem(product = product, onClick = { onProductClick(product) })
        }
    }
}
@Composable
fun ProductItem(product: Product,onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp).height(100.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(product.thumbnail)
                    .crossfade(true)
                    .networkCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build(),
                contentDescription = null,
                modifier = Modifier.size(64.dp)

            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = product.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "$${product.price}", style = MaterialTheme.typography.headlineSmall)
        }
    }
}