package com.amir.fallapp.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amir.fallapp.R
import com.amir.fallapp.model.Data
import com.amir.fallapp.storage.FallStorage
import com.amir.fallapp.storage.StoredFall
import com.amir.fallapp.ui.ShareBottomSheet
import com.amir.fallapp.ui.theme.FallappTheme
import com.amir.fallapp.utils.RetrofitInstance
import kotlinx.coroutines.launch

private data class TabItem(
    val route: String,
    val label: String,
    val icon: Int
)

@Composable
fun FallApp() {
    val context = LocalContext.current
    val storage = remember { FallStorage(context.applicationContext) }
    val history = remember {
        mutableStateListOf<StoredFall>().apply { addAll(storage.history()) }
    }
    val favorites = remember {
        mutableStateListOf<StoredFall>().apply { addAll(storage.favorites()) }
    }
    var darkTheme by remember { mutableStateOf(storage.isDarkTheme()) }
    var currentFall by remember { mutableStateOf(history.firstOrNull()?.data) }
    var selectedReading by remember { mutableStateOf<StoredFall?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var shareData by remember { mutableStateOf<Data?>(null) }
    val scope = rememberCoroutineScope()

    fun saveToHistory(data: Data) {
        val entry = StoredFall(data)
        history.removeAll { it.key == entry.key }
        history.add(0, entry)
        while (history.size > 60) history.removeAt(history.lastIndex)
        storage.saveHistory(history.toList())
    }

    fun toggleFavorite(data: Data) {
        val entry = StoredFall(data)
        val index = favorites.indexOfFirst { it.key == entry.key }
        if (index >= 0) {
            favorites.removeAt(index)
        } else {
            favorites.add(0, entry)
        }
        storage.saveFavorites(favorites.toList())
    }

    fun isFavorite(data: Data): Boolean {
        val key = StoredFall(data).key
        return favorites.any { it.key == key }
    }

    fun getFall() {
        if (isLoading) return
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitInstance.api.getFall()
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    currentFall = body.data
                    saveToHistory(body.data)
                } else {
                    errorMessage = when {
                        !response.isSuccessful -> "خطا در پاسخ سرور: ${response.code()}"
                        body == null -> "پاسخی از سرور دریافت نشد. دوباره تلاش کن."
                        else -> "فعلاً امکان گرفتن فال وجود ندارد. دوباره تلاش کن."
                    }
                }
            } catch (exception: Exception) {
                errorMessage = "خطا در اتصال به اینترنت. اتصال خود را بررسی کن."
            } finally {
                isLoading = false
            }
        }
    }

    val tabs = remember {
        listOf(
            TabItem("home", "خانه", R.drawable.ic_home),
            TabItem("history", "تاریخچه", R.drawable.ic_history),
            TabItem("favorites", "نشان‌شده‌ها", R.drawable.ic_favorite_border),
            TabItem("settings", "تنظیمات", R.drawable.ic_settings)
        )
    }

    FallappTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val destination = backStackEntry?.destination
            val showBottomBar = destination?.route != "detail"

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (showBottomBar) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 5.dp,
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                                    .height(76.dp)
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEach { tab ->
                                    val selected = destination?.hierarchy?.any { it.route == tab.route } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                painter = painterResource(tab.icon),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF00838F),
                                            selectedTextColor = Color(0xFF00838F),
                                            indicatorColor = Color(0xFFE0F2F1),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { contentPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.padding(contentPadding)
                ) {
                    composable("home") {
                        HomeScreen(
                            fallData = currentFall,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onGetFall = { getFall() },
                            onShare = { shareData = it }
                        )
                    }
                    composable("history") {
                        ReadingListScreen(
                            title = "تاریخچه فال‌ها",
                            subtitle = "فال‌هایی که قبلاً گرفته‌ای",
                            readings = history,
                            emptyTitle = "هنوز فالی نگرفته‌ای",
                            emptyDescription = "بعد از گرفتن اولین فال، اینجا می‌توانی دوباره آن را ببینی.",
                            isFavorite = { isFavorite(it.data) },
                            onOpen = {
                                selectedReading = it
                                navController.navigate("detail")
                            },
                            onFavorite = { toggleFavorite(it.data) }
                        )
                    }
                    composable("favorites") {
                        ReadingListScreen(
                            title = "فال‌های نشان‌شده",
                            subtitle = "غزل‌هایی که برای خودت نگه داشته‌ای",
                            readings = favorites,
                            emptyTitle = "هنوز فالی نشان نکرده‌ای",
                            emptyDescription = "از صفحه تاریخچه، کنار هر فال دکمه نشان را بزن.",
                            isFavorite = { true },
                            onOpen = {
                                selectedReading = it
                                navController.navigate("detail")
                            },
                            onFavorite = { toggleFavorite(it.data) }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            darkTheme = darkTheme,
                            historyCount = history.size,
                            favoritesCount = favorites.size,
                            onDarkThemeChange = {
                                darkTheme = it
                                storage.setDarkTheme(it)
                            },
                            onClearHistory = {
                                history.clear()
                                storage.clearHistory()
                            }
                        )
                    }
                    composable("detail") {
                        val reading = selectedReading
                        if (reading != null) {
                            ReadingDetailScreen(
                                reading = reading,
                                isFavorite = isFavorite(reading.data),
                                onBack = { navController.popBackStack() },
                                onFavorite = { toggleFavorite(reading.data) },
                                onShare = { shareData = reading.data }
                            )
                        }
                    }
                }
            }

            shareData?.let { data ->
                ShareBottomSheet(
                    data = data,
                    onDismiss = { shareData = null }
                )
            }
        }
    }
}
