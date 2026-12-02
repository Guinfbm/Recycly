package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifpe.recycly.data.Material
import com.ifpe.recycly.ui.theme.AmberLight
import com.ifpe.recycly.ui.theme.BodyGreen
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandLime
import com.ifpe.recycly.ui.theme.BrandMint
import com.ifpe.recycly.ui.theme.DarkGreenText
import com.ifpe.recycly.ui.theme.LightGreenBg
import com.ifpe.recycly.ui.theme.MutedGray
import com.ifpe.recycly.ui.theme.MutedGreen
import com.ifpe.recycly.ui.theme.PaleGreen

private data class InfoItem(val label: String, val value: String, val icon: String)

@Composable
fun DetailScreen(material: Material, currentUserId: String, onBack: () -> Unit, onCollect: (Material) -> Unit) {
    var coletado by remember { mutableStateOf(material.coletado) }
    var interesse by remember { mutableStateOf(false) }

    val emoji = when (material.categoria) {
        "Papel" -> "📄"
        "Plástico" -> "🍶"
        "Metal" -> "🥫"
        else -> "🍾"
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .background(BrandDeep),
        ) {
            // HERO
            Box(Modifier.fillMaxWidth().height(208.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val step = 20.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        var y = 0f
                        while (y < size.height) {
                            drawCircle(BrandMint.copy(alpha = 0.2f), 1.5.dp.toPx(), Offset(x, y))
                            y += step
                        }
                        x += step
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(80.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(material.categoriaColor.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, fontSize = 44.sp)
                }

                // Back
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 20.dp, top = 40.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("←", color = Color.White, fontSize = 18.sp)
                }

                // Category pill
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 20.dp, top = 40.dp)
                        .clip(CircleShape)
                        .background(material.categoriaColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(material.categoria, color = Color.White, fontSize = 12.sp,
                        fontWeight = FontWeight.Medium)
                }
            }

            // CONTENT
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(BrandCream)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top) {
                    Text(material.tipo, style = MaterialTheme.typography.headlineMedium,
                        color = BrandDeep, modifier = Modifier.weight(1f))
                    Box(
                        Modifier
                            .padding(start = 8.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (interesse) AmberLight else PaleGreen)
                            .clickable { interesse = !interesse },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (interesse) "🔔" else "🔕")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    Text("${material.tempo} · Postado por ", fontSize = 14.sp, color = MutedGreen)
                    Text(material.usuario, fontSize = 14.sp, color = BrandGreen,
                        fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(16.dp))
                Text(material.descricao, fontSize = 16.sp, color = BodyGreen, lineHeight = 24.sp)
                Spacer(Modifier.height(24.dp))

                // Info grid
                val infos = listOf(
                    InfoItem("Localização", material.bairro, "📍"),
                    InfoItem("Distância", material.distancia, "🗺"),
                    InfoItem("Quantidade", material.quantidade, "⚖"),
                    InfoItem("Status", if (coletado) "Coletado" else "Disponível", "✓")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoBox(infos[0], Modifier.weight(1f))
                    InfoBox(infos[1], Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoBox(infos[2], Modifier.weight(1f))
                    InfoBox(infos[3], Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))

                // Instruções
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LightGreenBg),
                ) {
                    Box(Modifier.width(3.dp).fillMaxHeight().background(BrandMint))
                    Column(Modifier.padding(16.dp)) {
                        Text("Instruções de coleta", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            color = BrandGreen)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Entre em contato com o usuário para combinar horário. Leve sacolas ou caixas adequadas para o transporte do material.",
                            fontSize = 14.sp, color = DarkGreenText,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Quem postou
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(16.dp),
                ) {
                    Text("POSTADO POR", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MutedGray)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(BrandGreen),
                            contentAlignment = Alignment.Center) {
                            Text(material.avatar, color = BrandLime, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(material.usuario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                color = BrandDeep)
                            Text("12 doações · Membro desde 2023", fontSize = 12.sp, color = MutedGray)
                        }
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LightGreenBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text("Contato", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                color = BrandGreen)
                        }
                    }
                }

                Spacer(Modifier.height(120.dp)) // espaço p/ CTA
            }
        }

        // CTA inferior
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, BrandCream, BrandCream)))
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Button(
                onClick = { if (!coletado && material.ownerId != currentUserId) onCollect(material) },
                enabled = !coletado && material.ownerId != currentUserId,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (coletado) PaleGreen else BrandGreen,
                    contentColor = if (coletado) DarkGreenText else BrandLime,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    when {
                        coletado -> "✓ Coleta confirmada"
                        material.ownerId == currentUserId -> "Sua publicação"
                        else -> "Quero coletar este material"
                    },
                    fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun InfoBox(item: InfoItem, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
    ) {
        Text(item.icon, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(item.label, fontSize = 12.sp, color = MutedGray)
        Text(item.value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = BrandDeep)
    }
}
