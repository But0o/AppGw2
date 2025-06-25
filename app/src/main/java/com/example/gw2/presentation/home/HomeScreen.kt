// app/src/main/java/com/example/gw2/presentation/home/HomeScreen.kt
package com.example.gw2.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gw2.data.model.ItemDetail
import com.example.gw2.presentation.components.SearchBar
import com.example.gw2.utils.FavoritesViewModel
import com.example.gw2.utils.ItemViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    itemViewModel: ItemViewModel,
    favoritesViewModel: FavoritesViewModel,
    onItemClick: (Int) -> Unit
) {
    // 1) Estado desde el ViewModel
    val items by itemViewModel.itemsFlow.collectAsState()

    // 2) Búsqueda local
    var query by remember { mutableStateOf("") }
    val filteredItems = remember(items, query) {
        if (query.isBlank()) emptyList()
        else items.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(
            query = query,
            onQueryChange = { query = it },
            onSearch = { /* no-op */ }
        )

        if (query.isNotBlank()) {
            // Modo búsqueda
            if (filteredItems.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No se encontraron ítems para “$query”", fontSize = 16.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredItems) { item ->
                        ItemRow(item = item, onClick = onItemClick)
                    }
                }
            }
        } else {
            // Modo normal: lista completa + recomendados + favoritos
            Text(
                text = "Objetos Recomendados",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )
            val recommended by homeViewModel.recommendedItems.collectAsState()
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(start = 16.dp)
            ) {
                items(recommended) { item ->
                    ItemCard(item = item, onClick = onItemClick)
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Objetos Favoritos",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )
            val user = FirebaseAuth.getInstance().currentUser
            val favItems by favoritesViewModel.favorites.collectAsState()

            when {
                user == null -> Text("Inicia sesión para guardar favoritos", modifier = Modifier.padding(16.dp))
                favItems.isEmpty() -> Text("Todavía no tienes favoritos.", modifier = Modifier.padding(16.dp))
                else -> LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .padding(start = 16.dp)
                ) {
                    items(favItems.take(5)) { item ->
                        ItemCard(item = item, onClick = onItemClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCard(item: ItemDetail, onClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .fillMaxHeight()
            .clickable { onClick(item.id) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            AsyncImage(
                model = item.icon,
                contentDescription = item.name,
                modifier = Modifier
                    .size(170.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Spacer(Modifier.height(8.dp))
            Text(item.name, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp))
        }
    }
}

@Composable
private fun ItemRow(item: ItemDetail, onClick: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(item.id) }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AsyncImage(
            model = item.icon,
            contentDescription = item.name,
            modifier = Modifier
                .size(56.dp)
                .clip(MaterialTheme.shapes.medium)
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(item.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp))
            val subtype = item.details?.type?.let { " – $it" } ?: ""
            Text("${item.type}$subtype", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp))
        }
    }
}
