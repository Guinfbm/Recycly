package com.ifpe.recycly.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifpe.recycly.data.Material
import com.ifpe.recycly.R
import com.ifpe.recycly.ui.theme.BrandAmber
import com.ifpe.recycly.ui.theme.BrandCream
import com.ifpe.recycly.ui.theme.BrandDeep
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandLime
import com.ifpe.recycly.ui.theme.DarkGreenText
import com.ifpe.recycly.ui.theme.LightGreenBg
import com.ifpe.recycly.ui.theme.MutedGray
import com.ifpe.recycly.ui.theme.MutedGreen
import com.ifpe.recycly.ui.theme.PaleGreen
import com.ifpe.recycly.ui.theme.RecyclyGreen
import com.ifpe.recycly.ui.theme.RecyclyGreenLight
import com.ifpe.recycly.ui.theme.RecyclyMintLight
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun HomeScreen(
    materials: List<Material>,
    onMaterialClick: (Material) -> Unit,
    onRemoveMaterial: (Material) -> Unit,
    onAddClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var showOnlyMine by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("lista") } // "lista" ou "mapa"

    val filteredMaterials = materials.filter { item ->
        val matchesCategory = selectedCategory == "Todos" || item.categoria.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = item.tipo.contains(searchQuery, ignoreCase = true) ||
                item.bairro.contains(searchQuery, ignoreCase = true) ||
                item.descricao.contains(searchQuery, ignoreCase = true) ||
                item.categoria.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch && (!showOnlyMine || item.usuario == "Você")
    }
    val categories = listOf("Todos") + materials.map { it.categoria }.distinct()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // Header Top Bar
            Surface(
                color = RecyclyGreen,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Recycly 🌿",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = RecyclyMintLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "São Paulo / Recife • Materiais Próximos",
                                    fontSize = 13.sp,
                                    color = RecyclyMintLight
                                )
                            }
                        }

                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { onProfileClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Perfil",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Buscar materiais no seu bairro...", fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Pesquisar",
                                tint = RecyclyGreen
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Limpar"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = RecyclyGreenLight,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // View Mode Switcher (≡ Lista vs ⊕ Mapa)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("lista" to "≡ Lista", "mapa" to "⊕ Mapa").forEach { (key, label) ->
                            val isSelected = activeTab == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable { activeTab = key }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) RecyclyGreen else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Category Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isSelected = showOnlyMine
                    Box(
                        modifier = Modifier.clip(CircleShape)
                            .background(if (isSelected) BrandGreen else PaleGreen)
                            .clickable { showOnlyMine = !showOnlyMine }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Meus", fontSize = 12.sp, fontWeight = FontWeight.Medium,
                            color = if (isSelected) BrandLime else DarkGreenText)
                    }
                }
                items(categories) { category ->
                    val isSelected = selectedCategory.equals(category, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) BrandGreen else PaleGreen)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) BrandLime else DarkGreenText
                        )
                    }
                }
            }

            // Main View Area: Lista ou Mapa Interativo
            if (activeTab == "mapa") {
                InteractiveMapView(
                    materials = filteredMaterials,
                    onMaterialClick = onMaterialClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                Text(
                    text = "${filteredMaterials.size} itens disponíveis perto de você",
                    fontSize = 12.sp,
                    color = MutedGray,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )

                if (filteredMaterials.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🌱", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Nenhum material encontrado",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDeep
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tente alterar os filtros ou a busca.",
                                fontSize = 14.sp,
                                color = MutedGray
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredMaterials, key = { it.id }) { m ->
                            MaterialCard(
                                material = m,
                                canRemove = m.usuario == "Você",
                                onClick = { onMaterialClick(m) },
                                onRemove = { onRemoveMaterial(m) }
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Bar
            BottomNav(
                onPost = onAddClick,
                onProfile = onProfileClick
            )
        }

        // Floating Action Button (+)
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = BrandAmber,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .systemBarsPadding()
                .padding(end = 20.dp, bottom = 80.dp)
                .size(56.dp)
        ) {
            Text("+", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MaterialCard(material: Material, canRemove: Boolean, onClick: () -> Unit, onRemove: () -> Unit) {
    val m = material
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(m.categoriaColor.copy(alpha = 0.13f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${m.categoriaEmoji} ${m.categoria}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = m.categoriaColor
                )
            }
            Text(text = m.tempo, fontSize = 12.sp, color = MutedGray)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = m.tipo,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrandDeep
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = m.descricao,
            fontSize = 14.sp,
            color = MutedGreen,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "📍 ${m.bairro} · ${m.distancia}", fontSize = 12.sp, color = MutedGray)
                Text(text = "⚖ ${m.quantidade}", fontSize = 12.sp, color = MutedGray)
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(BrandGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = m.avatar,
                    color = BrandLime,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (canRemove) {
            androidx.compose.material3.TextButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Apagar meu material")
                Spacer(Modifier.width(6.dp))
                Text("Apagar")
            }
        }
    }
}

@Composable
private fun BottomNav(onPost: () -> Unit, onProfile: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .drawBehind {
                drawLine(PaleGreen, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
            }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        NavItem("♻️", "Início", selected = true, onClick = {})
        NavItem("📦", "Postar", selected = false, onClick = onPost)
        NavItem("👤", "Perfil", selected = false, onClick = onProfile)
    }
}

@Composable
private fun NavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 20.sp)
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) BrandGreen else MutedGray
        )
    }
}

@Composable
fun InteractiveMapView(
    materials: List<Material>,
    onMaterialClick: (Material) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedMaterial by remember { mutableStateOf<Material?>(null) }
    val locatedMaterials = materials.filter { it.latitude != null && it.longitude != null }
    val defaultCenter = LatLng(-23.5631, -46.6815)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultCenter, 13f)
    }

    Box(modifier = modifier.background(LightGreenBg)) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = false),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
        ) {
            locatedMaterials.forEach { material ->
                val position = LatLng(material.latitude!!, material.longitude!!)
                Marker(
                    state = remember(material.id, position) { MarkerState(position = position) },
                    title = material.tipo,
                    snippet = "${material.bairro} • ${material.quantidade}",
                    icon = categoryMarkerIcon(context, material.categoria),
                    onClick = {
                        selectedMaterial = material
                        true
                    }
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    val positions = locatedMaterials.map { LatLng(it.latitude!!, it.longitude!!) }
                    when (positions.size) {
                        0 -> Unit
                        1 -> cameraPositionState.position = CameraPosition.fromLatLngZoom(positions.first(), 15f)
                        else -> {
                            val bounds = com.google.android.gms.maps.model.LatLngBounds.builder().apply {
                                positions.forEach(::include)
                            }.build()
                            cameraPositionState.move(CameraUpdateFactory.newLatLngBounds(bounds, 72))
                        }
                    }
                },
                modifier = Modifier.size(48.dp),
                containerColor = Color.White,
                contentColor = BrandGreen,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Enquadrar materiais")
            }
        }

        Box(
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
                .clip(RoundedCornerShape(12.dp)).background(BrandGreen.copy(alpha = 0.92f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = "${locatedMaterials.size} de ${materials.size} materiais com localização",
                color = BrandLime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (locatedMaterials.isEmpty()) {
            Text(
                text = "Nenhum material tem coordenadas cadastradas.",
                modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(12.dp))
                    .background(Color.White).padding(16.dp),
                color = BrandDeep
            )
        }

        // Selected Material Popup Card overlay
        AnimatedVisibility(
            visible = selectedMaterial != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            selectedMaterial?.let { mat ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMaterialClick(mat) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(mat.categoriaColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = mat.categoriaEmoji, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mat.tipo,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "📍 ${mat.bairro} • ${mat.distancia} • ${mat.quantidade}",
                                fontSize = 12.sp,
                                color = MutedGray
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { onMaterialClick(mat) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Text("Ver", fontSize = 13.sp, color = BrandLime, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = BrandLime,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun categoryMarkerIcon(context: android.content.Context, category: String): BitmapDescriptor? {
    val resourceId = when (category.lowercase()) {
        "plástico" -> R.drawable.material_plastico
        "eletrônico", "eletronico" -> R.drawable.material_eletronico
        "papel", "papelão" -> R.drawable.material_papel
        "vidro" -> R.drawable.material_vidro
        "metal" -> R.drawable.material_metal
        else -> return null
    }
    val bitmap = BitmapFactory.decodeResource(context.resources, resourceId) ?: return null
    val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 96, 96, true)
    return BitmapDescriptorFactory.fromBitmap(scaledBitmap)
}
