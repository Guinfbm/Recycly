package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifpe.recycly.data.Material
import com.ifpe.recycly.ui.theme.BodyGreen
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandLime
import com.ifpe.recycly.ui.theme.BrandMint
import com.ifpe.recycly.ui.theme.DarkGreenText
import com.ifpe.recycly.ui.theme.DisabledBtn
import com.ifpe.recycly.ui.theme.LightGreenBg
import com.ifpe.recycly.ui.theme.MutedGray
import com.ifpe.recycly.ui.theme.MutedGreen
import com.ifpe.recycly.ui.theme.PaleGreen

@Composable
fun PostScreen(
    onBack: () -> Unit,
    onMaterialCreated: ((Material) -> Unit)? = null
) {
    var categoria by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var posted by remember { mutableStateOf(false) }

    val catOpts = listOf(
        "Papel" to "📄", "Plástico" to "🍶", "Metal" to "🥫",
        "Vidro" to "🍾", "Eletrônico" to "💻", "Outro" to "📦",
    )

    if (posted) {
        Column(
            Modifier.fillMaxSize().background(BrandCream).systemBarsPadding().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(BrandGreen),
                contentAlignment = Alignment.Center) {
                Text("✓", fontSize = 44.sp, color = BrandLime)
            }
            Spacer(Modifier.height(32.dp))
            Text("Material postado!", style = MaterialTheme.typography.displaySmall,
                color = BrandDeep, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("Catadores e empresas próximas serão notificados. Obrigado por reciclar!",
                fontSize = 14.sp, color = MutedGreen, textAlign = TextAlign.Center)
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen, contentColor = BrandLime),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Ver minha postagem", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
        return
    }

    Box(Modifier.fillMaxSize().background(BrandCream)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            // Header
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(PaleGreen)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) { Text("←", color = BrandGreen) }
                Spacer(Modifier.width(16.dp))
                Text("Postar material", style = MaterialTheme.typography.headlineSmall, color = BrandDeep)
            }

            Column(
                Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Categorias
                Column {
                    FieldLabel("Categoria do material")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        catOpts.take(3).forEach { (label, icon) ->
                            CategoriaBtn(label, icon, categoria == label, Modifier.weight(1f)) {
                                categoria = label
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        catOpts.drop(3).forEach { (label, icon) ->
                            CategoriaBtn(label, icon, categoria == label, Modifier.weight(1f)) {
                                categoria = label
                            }
                        }
                    }
                }

                // Tipo
                Column {
                    FieldLabel("Descreva o material")
                    Spacer(Modifier.height(8.dp))
                    StyledInput(tipo, { tipo = it }, "Ex: Caixas de papelão, garrafas PET...")
                }

                // Descrição
                Column {
                    FieldLabel("Detalhes adicionais")
                    Spacer(Modifier.height(8.dp))
                    StyledInput(descricao, { descricao = it },
                        "Condição, se está higienizado, onde ficará disponível...", minLines = 3)
                }

                // Quantidade
                Column {
                    FieldLabel("Quantidade estimada")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("< 2 kg", "2–10 kg", "10–30 kg", "+ 30 kg").forEach { q ->
                            val active = quantidade == q
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) BrandGreen else Color.White)
                                    .clickable { quantidade = q }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(q, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                                    color = if (active) BrandLime else DarkGreenText)
                            }
                        }
                    }
                }

                // Localização
                Column {
                    FieldLabel("Localização")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(Color.White).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("📍")
                        Spacer(Modifier.width(12.dp))
                        Text("Vila Madalena, São Paulo — SP", fontSize = 14.sp,
                            color = BodyGreen, modifier = Modifier.weight(1f))
                        Text("Alterar", fontSize = 12.sp, fontWeight = FontWeight.Medium,
                            color = BrandMint)
                    }
                }

                // Foto
                Column {
                    FieldLabel("Foto (opcional)")
                    Spacer(Modifier.height(8.dp))
                    Column(
                        Modifier.fillMaxWidth().height(112.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("📷", fontSize = 24.sp)
                        Text("Toque para adicionar foto", fontSize = 12.sp, color = MutedGray)
                    }
                }

                // Dica
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LightGreenBg),
                ) {
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.width(3.dp).fillMaxHeight().background(BrandMint))
                        Text(
                            "💡 Materiais com foto e descrição detalhada têm 3× mais chance de serem coletados rapidamente.",
                            fontSize = 12.sp, color = DarkGreenText,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                Spacer(Modifier.height(100.dp))
            }
        }

        // CTA
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(BrandCream)
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            val enabled = categoria.isNotEmpty() && tipo.isNotEmpty()
            Button(
                onClick = {
                    if (enabled) {
                        val newMat = Material(
                            id = (System.currentTimeMillis() % 100000).toInt(),
                            tipo = tipo,
                            descricao = if (descricao.isBlank()) "Sem descrição" else descricao,
                            quantidade = if (quantidade.isBlank()) "~5 kg" else quantidade,
                            bairro = "Vila Madalena",
                            cidade = "São Paulo",
                            distancia = "0,1 km",
                            tempo = "Agora",
                            categoria = categoria,
                            usuario = "Você",
                            avatar = "VC"
                        )
                        onMaterialCreated?.invoke(newMat)
                        posted = true
                    }
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (enabled) BrandGreen else DisabledBtn,
                    contentColor = if (enabled) BrandLime else MutedGray,
                    disabledContainerColor = DisabledBtn,
                    disabledContentColor = MutedGray,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Publicar material", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        color = MutedGray, letterSpacing = 0.5.sp)
}

@Composable
private fun CategoriaBtn(label: String, icon: String, active: Boolean,
                         modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) BrandGreen else Color.White)
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            color = if (active) BrandLime else BodyGreen)
    }
}

@Composable
private fun StyledInput(value: String, onValueChange: (String) -> Unit,
                        placeholder: String, minLines: Int = 1) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        if (value.isEmpty()) {
            Text(placeholder, fontSize = 14.sp, color = MutedGray)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(color = BrandDeep, fontSize = 14.sp),
            cursorBrush = SolidColor(BrandGreen),
            minLines = minLines,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
