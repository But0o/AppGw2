// app/src/main/java/com/example/gw2/presentation/profile/ProfileScreen.kt
package com.example.gw2.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gw2.R
import com.example.gw2.presentation.components.ItemCard
import com.example.gw2.utils.FavoritesViewModel
import com.example.gw2.utils.ProfileViewModelFactory
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(
    favoritesViewModel: FavoritesViewModel,
    onLogout: () -> Unit,
    viewModel: UserProfileViewModel = viewModel(factory = ProfileViewModelFactory())
) {
    // Estado de la cuenta
    val account by viewModel.account.collectAsState()
    // Campo local para introducir la API Key
    var apiKeyInput by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // ── CABECERA: FOTO + NOMBRE + RANK ───
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    .clickable {
                        // TODO: integrar selector de imagen
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_user_placeholder),
                    contentDescription = "Placeholder usuario",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text = account?.name ?: "Sin nombre",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Rank WvW: ${account?.wvwRank ?: 0}",
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── API KEY ─────────────────────────
        OutlinedTextField(
            value = apiKeyInput,
            onValueChange = { apiKeyInput = it },
            label = { Text("API Key GW2") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { viewModel.updateApiKey(apiKeyInput) },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Cargar datos")
        }

        Spacer(Modifier.height(24.dp))

        // ── SCROLL HORIZONTAL DLC ────────────
        Text("DLC Disponibles:", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(account?.access.orEmpty()) { dlc ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 4.dp
                ) {
                    Text(
                        text = dlc,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        // ── SCROLL FAVORITES ITEMS ───────────
        Text(
            text = "Tus Favoritos",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )

        // Colectamos el Flow<List<ItemDetail>>
        val favItems by favoritesViewModel.favorites.collectAsState()

        if (favItems.isEmpty()) {
            Text(
                "No tienes favoritos aún",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(start = 16.dp)
            ) {
                items(favItems.take(5)) { item ->
                    ItemCard(item = item)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── LOGOUT ───────────────────────────
        Button(
            onClick = {
                // 1) Cierra la sesión de Firebase…
                FirebaseAuth.getInstance().signOut()
                // 2) Navega fuera (por ejemplo a login)
                onLogout()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}
