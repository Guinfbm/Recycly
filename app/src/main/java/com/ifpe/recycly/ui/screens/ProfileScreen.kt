package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandLime
import com.ifpe.recycly.ui.theme.BrandMint
import com.ifpe.recycly.ui.theme.LightGreenBg
import com.ifpe.recycly.ui.theme.MidMint
import com.ifpe.recycly.ui.theme.MutedGray

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val doacoes = listOf(
        Triple("📄", "Papelão", "15 set · 12 kg"),
        Triple("🥫", "Latas", "02 set · 3 kg"),
        Triple("🍶", "Plástico", "28 ago · 5 kg"),
    )

    Box(Modifier.fillMaxSize().background(BrandCream)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            // Header verde
            Column(Modifier.fillMaxWidth().background(BrandDeep).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center,
                    ) { Text("←", color = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Text("Meu perfil", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                }

                Spacer(Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(BrandGreen),
                        contentAlignment = Alignment.Center) {
                        Text("MS", color = BrandLime, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(20.dp))
                    Column {
                        Text("Maria Souza", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text("Vila Madalena · Membro desde 2023", color = BrandMint, fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBox("12", "Doações", Modifier.weight(1f))
                    StatBox("48 kg", "Reciclados", Modifier.weight(1f))
                    StatBox("9", "Catadores", Modifier.weight(1f))
                }
            }

            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Impacto
                Column {
                    SectionTitle("Impacto ambiental")
                    Spacer(Modifier.height(12.dp))
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(LightGreenBg).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ImpactRow("🌳 Árvores equivalentes poupadas", "4,2")
                        ImpactRow("💧 Água economizada", "1.200 L")
                        ImpactRow("🌍 CO₂ evitado", "22 kg")
                    }
                }

                // Histórico
                Column {
                    SectionTitle("Últimas doações")
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        doacoes.forEach { (icon, tipo, meta) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                    .background(Color.White).padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(icon, fontSize = 24.sp)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tipo, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = BrandDeep)
                                    Text(meta, fontSize = 12.sp, color = MutedGray)
                                }
                                Box(
                                    Modifier.clip(RoundedCornerShape(50)).background(LightGreenBg)
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Text("Coletado ✓", fontSize = 12.sp, fontWeight = FontWeight.Medium,
                                        color = BrandGreen)
                                }
                            }
                        }
                    }
                }

                // Tipo de conta
                Column {
                    SectionTitle("Tipo de conta")
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccountTile("🏠", "Morador", "Descarte materiais recicláveis", active = true)
                        AccountTile("♻️", "Catador", "Colete materiais e gere renda", active = false)
                        AccountTile("🏢", "Empresa", "Parceria para coleta em larga escala", active = false)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatBox(valor: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(valor, style = MaterialTheme.typography.headlineSmall, color = BrandMint)
        Text(label, fontSize = 12.sp, color = MidMint)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        color = MutedGray, letterSpacing = 0.5.sp)
}

@Composable
private fun ImpactRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = BrandGreen)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = BrandGreen)
    }
}

@Composable
private fun AccountTile(icon: String, title: String, desc: String, active: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (active) BrandGreen else Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                color = if (active) BrandLime else BrandDeep)
            Text(desc, fontSize = 12.sp, color = if (active) BrandMint else MutedGray)
        }
        if (active) {
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(BrandMint.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) { Text("Ativo", fontSize = 12.sp, color = BrandMint) }
        }
    }
}
