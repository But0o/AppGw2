// app/src/main/java/com/example/gw2/presentation/components/BottomNavigationBar.kt
package com.example.gw2.presentation.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import com.google.firebase.auth.FirebaseAuth

@Composable
fun BottomNavigationBar(navController: NavController) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    // Revisa si hay usuario logueado
    val currentUser = FirebaseAuth.getInstance().currentUser

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            selected = currentRoute == "home",
            onClick = { navController.navigate("home") }
        )
        NavigationBarItem(
            icon = {
                Icon(
                    if (currentRoute == "favorites") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favoritos"
                )
            },
            selected = currentRoute == "favorites",
            onClick = { navController.navigate("favorites") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Perfil") },
            selected = currentRoute == "profile",
            onClick = {
                if (currentUser == null) {
                    // Si es “guest”, lo mandamos a login
                    navController.navigate("login") {
                        // evita múltiples instancias en el back stack
                        popUpTo("home") { inclusive = false }
                    }
                } else {
                    navController.navigate("profile")
                }
            }
        )
    }
}
