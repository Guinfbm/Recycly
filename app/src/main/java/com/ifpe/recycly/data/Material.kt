package com.ifpe.recycly.data

import androidx.compose.ui.graphics.Color
import com.ifpe.recycly.ui.theme.BrandEarth
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandMint
import com.ifpe.recycly.ui.theme.MidMint
import com.ifpe.recycly.ui.theme.RecyclyAmber
import com.ifpe.recycly.ui.theme.RecyclyBlue
import com.ifpe.recycly.ui.theme.RecyclyRed

data class Material(
    val id: Int,
    val tipo: String,
    val descricao: String,
    val quantidade: String,
    val bairro: String,
    val cidade: String = "São Paulo",
    val distancia: String = "1.0 km",
    val tempo: String = "Agora",
    val categoria: String = "Outros",
    val categoriaColorParam: Color? = null,
    val usuario: String = "Doador",
    val avatar: String = "D",
    val coletado: Boolean = false,
    val contato: String = "(11) 99876-5432",
    val endereco: String = "Rua das Flores, 123",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val documentId: String = "",
    val ownerId: String = "",
    val collectedBy: String = ""
) {
    val categoriaEmoji: String
        get() = when (categoria.lowercase()) {
            "papel", "papelão" -> "📄"
            "plástico" -> "🍶"
            "metal" -> "🥫"
            "vidro" -> "🍾"
            "eletrônico" -> "💻"
            "madeira" -> "🪵"
            "borracha" -> "🛞"
            else -> "📦"
        }

    val categoriaColor: Color
        get() = categoriaColorParam ?: when (categoria.lowercase()) {
            "plástico" -> RecyclyBlue
            "papel", "papelão" -> BrandEarth
            "metal" -> RecyclyAmber
            "madeira" -> BrandGreen
            "vidro" -> BrandMint
            "eletrônico", "borracha" -> MidMint
            else -> RecyclyRed
        }
}
