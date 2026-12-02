package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ifpe.recycly.data.AuthService
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLogin: (AuthService.User) -> Unit, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AuthForm(title = "Entrar", submitLabel = "Entrar", onSubmit = { context, setLoading, setError ->
        setLoading(true)
        setError("")
        AuthService.login(email, password).also { result ->
            setLoading(false)
            when (result) {
                is AuthService.AuthResult.Success -> onLogin(result.user)
                is AuthService.AuthResult.Error -> setError(result.message)
            }
        }
    }, footer = { TextButton(onClick = onRegister) { Text("Não tem conta? Cadastre-se") } }) {
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("E-mail") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Senha") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
    }
}

@Composable
fun RegisterScreen(onRegistered: (AuthService.User) -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    AuthForm(title = "Criar conta", submitLabel = "Cadastrar", onSubmit = { context, setLoading, setError ->
        if (password != confirmPassword) {
            setError("As senhas não coincidem.")
        } else {
            setLoading(true)
            setError("")
            AuthService.register(name, email, password).also { result ->
                setLoading(false)
                when (result) {
                    is AuthService.AuthResult.Success -> onRegistered(result.user)
                    is AuthService.AuthResult.Error -> setError(result.message)
                }
            }
        }
    }, footer = { TextButton(onClick = onLogin) { Text("Já tem conta? Entrar") } }) {
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nome completo") }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("E-mail") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Senha (mínimo 8 caracteres)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        OutlinedTextField(confirmPassword, { confirmPassword = it }, Modifier.fillMaxWidth(), label = { Text("Confirmar senha") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
    }
}

@Composable
private fun AuthForm(
    title: String,
    submitLabel: String,
    onSubmit: suspend (android.content.Context, (Boolean) -> Unit, (String) -> Unit) -> Unit,
    footer: @Composable () -> Unit,
    fields: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(BrandCream).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Recycly 🌿", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = BrandGreen)
        Spacer(Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = BrandDeep)
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = fields)
        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { scope.launch { onSubmit(context, { loading = it }, { error = it }) } }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.height(20.dp)) else Text(submitLabel)
        }
        footer()
    }
}
