package com.ifpe.recycly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(BrandCream)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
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
            }
        }
    }
}
