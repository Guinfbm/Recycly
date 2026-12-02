package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.ifpe.recycly.data.UserProfile
import com.ifpe.recycly.data.UserService
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandLime
import com.ifpe.recycly.ui.theme.MutedGray
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    userId: String,
    initialName: String,
    email: String,
    postedMaterials: List<Int>,
    collectedMaterials: List<Int>,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNameSaved: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var profile by remember(userId, email) { mutableStateOf<UserProfile?>(null) }
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var neighborhood by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(userId, email) {
        loading = true
        runCatching { UserService.load(context, userId, initialName, email) }
            .onSuccess { loaded ->
                profile = loaded
                name = loaded.nome
                phone = loaded.telefone
                city = loaded.cidade
                neighborhood = loaded.bairro
                about = loaded.sobreMim
            }
            .onFailure { snackbar.showSnackbar("Não foi possível carregar seu perfil.") }
        loading = false
    }

    Scaffold(
        containerColor = BrandCream,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { scaffoldPadding ->
        Column(Modifier.fillMaxSize().padding(scaffoldPadding)) {
            Row(
                Modifier.fillMaxWidth().background(BrandDeep).padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onBack) { Text("‹", color = Color.White, fontSize = 28.sp) }
                    Text("Meu perfil", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                }
                TextButton(onClick = onLogout) { Text("Sair", color = Color.White) }
            }

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = BrandGreen) }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActivityCount(postedMaterials.size, "Postados", Modifier.weight(1f))
                        ActivityCount(collectedMaterials.size, "Coletados", Modifier.weight(1f))
                    }
                    Text("Seus dados", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MutedGray)
                    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nome completo") }, singleLine = true)
                    OutlinedTextField(email, {}, Modifier.fillMaxWidth(), label = { Text("E-mail") }, enabled = false, readOnly = true, singleLine = true)
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = formatBrazilPhone(it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Telefone (opcional)") },
                        placeholder = { Text("(00) 00000-0000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                    OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("Cidade") }, singleLine = true)
                    OutlinedTextField(neighborhood, { neighborhood = it }, Modifier.fillMaxWidth(), label = { Text("Bairro") }, singleLine = true)
                    OutlinedTextField(about, { about = it }, Modifier.fillMaxWidth(), label = { Text("Sobre mim (opcional)") }, minLines = 3)
                    Button(
                        onClick = {
                            val current = profile ?: UserProfile(userId, initialName, email)
                            saving = true
                            scope.launch {
                                runCatching {
                                    UserService.save(context, current.copy(
                                        nome = name,
                                        telefone = phone,
                                        cidade = city,
                                        bairro = neighborhood,
                                        sobreMim = about,
                                        postados = postedMaterials,
                                        coletados = collectedMaterials
                                    ))
                                }.onSuccess { saved ->
                                    profile = saved
                                    onNameSaved(saved.nome)
                                    snackbar.showSnackbar("Perfil atualizado com sucesso.")
                                }.onFailure {
                                    snackbar.showSnackbar("Não foi possível salvar as alterações.")
                                }
                                saving = false
                            }
                        },
                        enabled = !saving && name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Salvar alterações")
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun formatBrazilPhone(input: String): String {
    val digits = input.filter(Char::isDigit).take(11)
    return when {
        digits.isEmpty() -> ""
        digits.length < 3 -> "(${digits}"
        digits.length <= 7 -> "(${digits.substring(0, 2)}) ${digits.substring(2)}"
        digits.length <= 10 -> "(${digits.substring(0, 2)}) ${digits.substring(2, 6)}-${digits.substring(6)}"
        else -> "(${digits.substring(0, 2)}) ${digits.substring(2, 7)}-${digits.substring(7)}"
    }
}

@Composable
private fun ActivityCount(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(BrandGreen).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$value", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandLime)
        Text(label, fontSize = 13.sp, color = Color.White)
    }
}
