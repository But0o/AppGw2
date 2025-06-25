// app/src/main/java/com/example/gw2/presentation/MainAppContent.kt
package com.example.gw2.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gw2.data.RetrofitInstance
import com.example.gw2.data.local.AppDatabase
import com.example.gw2.data.repository.FavoritesRepository
import com.example.gw2.data.repository.ItemRepository
import com.example.gw2.presentation.auth.LoginScreen
import com.example.gw2.presentation.components.BottomNavigationBar
import com.example.gw2.presentation.favorites.FavoritesScreen
import com.example.gw2.presentation.home.HomeScreen
import com.example.gw2.presentation.home.HomeViewModel
import com.example.gw2.presentation.profile.ProfileScreen
import com.example.gw2.presentation.screens.DetailScreen
import com.example.gw2.presentation.screens.LoadingScreen
import com.example.gw2.presentation.utils.HomeViewModelFactory
import com.example.gw2.utils.FavoritesViewModel
import com.example.gw2.utils.FavoritesViewModelFactory
import com.example.gw2.utils.ItemViewModel
import com.example.gw2.utils.ItemViewModelFactory
import com.example.gw2.utils.SplashViewModel
import com.example.gw2.utils.SplashViewModelFactory

@Composable
fun MainAppContent() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in listOf("home", "favorites", "profile")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            // ——— 1) SPLASH —————————————————————————————————————————
            composable("splash") {
                // Obtengo el ViewModel y DAOs como antes
                val context   = LocalContext.current
                val db        = AppDatabase.getInstance(context)
                val itemDao   = db.itemDao()
                val detailDao = db.itemDetailDao()
                val repo = ItemRepository(
                    api       = RetrofitInstance.api,
                    itemDao   = itemDao,
                    detailDao = detailDao
                )

                val splashVm: SplashViewModel = viewModel(
                    factory = SplashViewModelFactory(
                        detailDao = detailDao,
                        repository = repo,
                        itemDao = itemDao
                    )
                )

                // 1) Lanzamos la carga UNA sola vez al componer
                LaunchedEffect(Unit) {
                    splashVm.loadAllItems()
                }

                val currentCount by splashVm.currentCount.collectAsState()
                val totalCount   by splashVm.totalCount.collectAsState()
                val isComplete   by splashVm.isLoadingComplete.collectAsState()

                LoadingScreen(
                    currentCount = currentCount,
                    totalCount = totalCount,
                )

                // cuando isComplete cambia a true, navegamos
                LaunchedEffect(isComplete) {
                    if (isComplete) {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            }

            // ——— 2) LOGIN —————————————————————————————————————————
            composable("login") {
                LoginScreen(
                    onLoggedWithEmail  = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onLoggedWithGoogle = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onGuestContinue    = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // ——— 3) HOME —————————————————————————————————————————
            composable("home") {
                val context   = LocalContext.current
                val db        = AppDatabase.getInstance(context)
                val itemDao   = db.itemDao()
                val detailDao = db.itemDetailDao()

                // Inyectamos DAOs también en Home/Item view‐models
                val repo = ItemRepository(
                    api       = RetrofitInstance.api,
                    itemDao   = itemDao,
                    detailDao = detailDao
                )

                val homeVm: HomeViewModel = viewModel(
                    factory = HomeViewModelFactory(repo)
                )
                val itemVm: ItemViewModel = viewModel(
                    factory = ItemViewModelFactory(repo)
                )
                val favVm: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModelFactory(
                        repository = FavoritesRepository(),
                        api        = RetrofitInstance.api
                    )
                )

                HomeScreen(
                    homeViewModel      = homeVm,
                    itemViewModel      = itemVm,
                    favoritesViewModel = favVm,
                    onItemClick        = { id -> navController.navigate("detail/$id") }
                )
            }

            // ——— 4) FAVORITES —————————————————————————————————————————
            composable("favorites") {
                val favVm: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModelFactory(
                        repository = FavoritesRepository(),
                        api        = RetrofitInstance.api
                    )
                )

                FavoritesScreen(
                    favoritesViewModel = favVm,
                    onItemClick        = { id -> navController.navigate("detail/$id") }
                )
            }

            // ——— 5) DETAIL —————————————————————————————————————————
            composable("detail/{itemId}") { backStackEntry ->
                val itemId = backStackEntry.arguments
                    ?.getString("itemId")
                    ?.toIntOrNull() ?: 0

                val context   = LocalContext.current
                val db        = AppDatabase.getInstance(context)
                val itemDao   = db.itemDao()
                val detailDao = db.itemDetailDao()

                DetailScreen(
                    itemId    = itemId.toString(),
                    itemDao   = itemDao,
                    detailDao = detailDao
                )
            }

            // ——— 6) PROFILE —————————————————————————————————————————
            composable("profile") {
                val context = LocalContext.current
                val db = AppDatabase.getInstance(context)
                val itemDao = db.itemDao()
                val detailDao = db.itemDetailDao()
                val repo = ItemRepository(
                    api       = RetrofitInstance.api,
                    itemDao   = itemDao,
                    detailDao = detailDao
                )
                // ViewModel de favoritos
                val favVm: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModelFactory(
                        repository = FavoritesRepository(),
                        api        = RetrofitInstance.api
                    )
                )

                ProfileScreen(
                    favoritesViewModel = favVm,
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

        }
    }
}

