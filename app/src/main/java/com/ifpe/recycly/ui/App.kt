package com.ifpe.recycly.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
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
import com.ifpe.recycly.data.AuthService
import com.ifpe.recycly.ui.screens.DetailScreen
import com.ifpe.recycly.ui.screens.HomeScreen
import com.ifpe.recycly.ui.screens.OnboardingScreen
import com.ifpe.recycly.ui.screens.PostScreen
import com.ifpe.recycly.ui.screens.ProfileScreen
import com.ifpe.recycly.ui.screens.LoginScreen
import com.ifpe.recycly.ui.screens.RegisterScreen
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Login : Screen
    data object Register : Screen
    data object Home : Screen
    data class Detail(val material: Material) : Screen
    data object Post : Screen
    data object Profile : Screen
}

@Composable
fun App() {
    val context = LocalContext.current
    val initialUser = remember { AuthService.currentUser() }
    var screen by remember { mutableStateOf<Screen>(if (initialUser != null) Screen.Home else Screen.Login) }
    var userName by remember { mutableStateOf(initialUser?.name.orEmpty()) }
    var userEmail by remember { mutableStateOf(initialUser?.email.orEmpty()) }
    var userId by remember { mutableStateOf(initialUser?.id.orEmpty()) }
    val scope = rememberCoroutineScope()
    val materialsList = remember { mutableStateListOf<Material>() }

    Scaffold(
        bottomBar = {
            if (screen !is Screen.Login && screen !is Screen.Register) {
            RecyclyBottomBar(
                currentScreen = screen,
                onHome = { screen = Screen.Home },
                onPost = { screen = Screen.Post },
                onProfile = { screen = Screen.Profile }
            )
            }
        }
    ) { contentPadding ->
    androidx.compose.foundation.layout.Box(Modifier.padding(contentPadding)) {
    when (val s = screen) {
        Screen.Login -> LoginScreen(onLogin = { user ->
            userName = user.name
            userEmail = user.email
            userId = user.id
            screen = Screen.Home
        }, onRegister = { screen = Screen.Register })
        Screen.Register -> RegisterScreen(onRegistered = { user ->
            userName = user.name
            userEmail = user.email
            userId = user.id
            screen = Screen.Home
        }, onLogin = { screen = Screen.Login })
        Screen.Home -> HomeScreen(
            materials = materialsList,
            onMaterialClick = { screen = Screen.Detail(it) },
            onRemoveMaterial = { material -> materialsList.removeAll { it.id == material.id } },
            onAddClick = { screen = Screen.Post },
            onProfileClick = { screen = Screen.Profile },
            onLogout = {
                scope.launch {
                    AuthService.logout()
                    userName = ""
                    userEmail = ""
                    userId = ""
                    screen = Screen.Login
                }
            }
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
        Screen.Profile -> ProfileScreen(
            userId = userId,
            initialName = userName,
            email = userEmail,
            postedMaterials = materialsList.filter { it.usuario == "Você" }.map { it.id },
            collectedMaterials = emptyList(),
            onBack = { screen = Screen.Home },
            onLogout = {
                scope.launch {
                    AuthService.logout()
                    userName = ""
                    userEmail = ""
                    userId = ""
                    screen = Screen.Login
                }
            },
            onNameSaved = { newName ->
                userName = newName
                scope.launch { AuthService.updateDisplayName(newName) }
            }
        )
    }
    }
    }
}

@Composable
private fun RecyclyBottomBar(currentScreen: Screen, onHome: () -> Unit, onPost: () -> Unit, onProfile: () -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 2.dp) {
        NavigationBarItem(selected = currentScreen == Screen.Home || currentScreen is Screen.Detail,
            onClick = onHome, icon = { Text("♻️") }, label = { Text("Início") })
        NavigationBarItem(selected = currentScreen == Screen.Post, onClick = onPost,
            icon = { Text("📦") }, label = { Text("Postar") })
        NavigationBarItem(selected = currentScreen == Screen.Profile, onClick = onProfile,
            icon = { Text("👤") }, label = { Text("Perfil") })
    }
}
