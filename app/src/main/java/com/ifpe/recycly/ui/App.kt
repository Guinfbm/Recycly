package com.ifpe.recycly.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
