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
import com.ifpe.recycly.data.MaterialService
import androidx.compose.runtime.LaunchedEffect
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
    var materialError by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) runCatching { MaterialService.list() }
            .onSuccess { materialsList.clear(); materialsList.addAll(it) }
            .onFailure { materialError = "Não foi possível carregar os materiais. Confira a conexão e as regras do Firestore." }
    }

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
            currentUserId = userId,
            materials = materialsList,
            onMaterialClick = { screen = Screen.Detail(it) },
            onRemoveMaterial = { material -> scope.launch {
                runCatching { MaterialService.delete(material, userId) }
                    .onSuccess { materialsList.removeAll { it.documentId == material.documentId } }
                    .onFailure { materialError = it.message ?: "Não foi possível apagar a publicação." }
            } },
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
            currentUserId = userId,
            onBack = { screen = Screen.Home },
            onCollect = { material -> scope.launch {
                runCatching { MaterialService.collect(material, userId) }
                    .onSuccess { updated ->
                        val index = materialsList.indexOfFirst { it.documentId == updated.documentId }
                        if (index >= 0) materialsList[index] = updated.copy(coletado = true, collectedBy = userId)
                        screen = Screen.Home
                    }
                    .onFailure { materialError = it.message ?: "Não foi possível registrar a coleta." }
            } }
        )
        Screen.Post -> PostScreen(
            onBack = { screen = Screen.Home },
            onMaterialCreated = { newMat -> scope.launch {
                runCatching { MaterialService.create(newMat, userId, userName) }
                    .onSuccess {
                        runCatching { MaterialService.list() }.onSuccess { materialsList.clear(); materialsList.addAll(it) }
                        materialError = ""
                        screen = Screen.Home
                    }
                    .onFailure { materialError = it.message ?: "Não foi possível publicar o material." }
            }
            }
        )
        Screen.Profile -> ProfileScreen(
            userId = userId,
            initialName = userName,
            email = userEmail,
            postedMaterials = materialsList.filter { it.ownerId == userId }.map { it.id },
            collectedMaterials = materialsList.filter { it.collectedBy == userId }.map { it.id },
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
