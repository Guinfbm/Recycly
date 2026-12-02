package com.ifpe.recycly.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ifpe.recycly.data.Material
import com.ifpe.recycly.ui.screens.DetailScreen
import com.ifpe.recycly.ui.screens.HomeScreen
import com.ifpe.recycly.ui.screens.OnboardingScreen
import com.ifpe.recycly.ui.screens.PostScreen
import com.ifpe.recycly.ui.screens.ProfileScreen

sealed interface Screen {
    data object Onboarding : Screen
    data object Home : Screen
    data class Detail(val material: Material) : Screen
    data object Post : Screen
    data object Profile : Screen
}

@Composable
fun App() {
    var screen by remember { mutableStateOf<Screen>(Screen.Onboarding) }
    val materialsList = remember { mutableStateListOf<Material>() }

    Scaffold(
        bottomBar = {
            RecyclyBottomBar(
                currentScreen = screen,
                onHome = { screen = Screen.Home },
                onPost = { screen = Screen.Post },
                onProfile = { screen = Screen.Profile }
            )
        }
    ) { contentPadding ->
    androidx.compose.foundation.layout.Box(Modifier.padding(contentPadding)) {
    when (val s = screen) {
        Screen.Onboarding -> OnboardingScreen(
            onStartClick = { screen = Screen.Home },
            onProfileClick = { screen = Screen.Profile }
        )
        Screen.Home -> HomeScreen(
            materials = materialsList,
            onMaterialClick = { screen = Screen.Detail(it) },
            onRemoveMaterial = { material -> materialsList.removeAll { it.id == material.id } },
            onAddClick = { screen = Screen.Post },
            onProfileClick = { screen = Screen.Profile }
        )
        is Screen.Detail -> DetailScreen(
            material = s.material,
            onBack = { screen = Screen.Home }
        )
        Screen.Post -> PostScreen(
            onBack = { screen = Screen.Home },
            onMaterialCreated = { newMat ->
                materialsList.add(0, newMat)
                screen = Screen.Home
            }
        )
        Screen.Profile -> ProfileScreen(onBack = { screen = Screen.Home })
    }
    }
    }
}

@Composable
private fun RecyclyBottomBar(currentScreen: Screen, onHome: () -> Unit, onPost: () -> Unit, onProfile: () -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 2.dp) {
        NavigationBarItem(selected = currentScreen == Screen.Home || currentScreen == Screen.Onboarding || currentScreen is Screen.Detail,
            onClick = onHome, icon = { Text("♻️") }, label = { Text("Início") })
        NavigationBarItem(selected = currentScreen == Screen.Post, onClick = onPost,
            icon = { Text("📦") }, label = { Text("Postar") })
        NavigationBarItem(selected = currentScreen == Screen.Profile, onClick = onProfile,
            icon = { Text("👤") }, label = { Text("Perfil") })
    }
}
