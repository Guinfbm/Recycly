package com.ifpe.recycly.data

import com.ifpe.recycly.ui.theme.BrandEarth
import com.ifpe.recycly.ui.theme.BrandGreen
import com.ifpe.recycly.ui.theme.BrandMint
import com.ifpe.recycly.ui.theme.MidMint

object SampleData {
    val materiais = listOf(
        Material(
            id = 1,
            tipo = "Papelão e papel",
            descricao = "Caixas de mudança, jornais velhos e revistas. Bem embalados e secos.",
            quantidade = "~12 kg",
            bairro = "Vila Madalena",
            cidade = "São Paulo",
            distancia = "0,4 km",
            tempo = "Há 20 min",
            categoria = "Papel",
            categoriaColorParam = BrandEarth,
            usuario = "Maria Souza",
            avatar = "MS",
            latitude = -23.5558,
            longitude = -46.6910
        ),
        Material(
            id = 2,
            tipo = "Garrafas PET",
            descricao = "Garrafas de refrigerante e água mineral, todas higienizadas.",
            quantidade = "~4 kg",
            bairro = "Pinheiros",
            cidade = "São Paulo",
            distancia = "1,1 km",
            tempo = "Há 45 min",
            categoria = "Plástico",
            categoriaColorParam = BrandGreen,
            usuario = "Carlos Lima",
            avatar = "CL",
            latitude = -23.5673,
            longitude = -46.7011
        ),
        Material(
            id = 3,
            tipo = "Latinhas de alumínio",
            descricao = "Latinhas de cerveja e refrigerante, amassadas e limpas.",
            quantidade = "~2 kg",
            bairro = "Consolação",
            cidade = "São Paulo",
            distancia = "2,3 km",
            tempo = "Há 1h",
            categoria = "Metal",
            categoriaColorParam = BrandMint,
            usuario = "Ana Ferreira",
            avatar = "AF",
            latitude = -23.5525,
            longitude = -46.6570
        ),
        Material(
            id = 4,
            tipo = "Vidro variado",
            descricao = "Potes de conserva, garrafas de vinho e azeite. Sem tampas metálicas.",
            quantidade = "~8 kg",
            bairro = "Itaim Bibi",
            cidade = "São Paulo",
            distancia = "3,0 km",
            tempo = "Há 2h",
            categoria = "Vidro",
            categoriaColorParam = MidMint,
            usuario = "Pedro Alves",
            avatar = "PA",
            latitude = -23.5850,
            longitude = -46.6818
        )
    )

    val sampleMaterials: List<Material> get() = materiais

    val categorias = listOf("Todos", "Papel", "Plástico", "Metal", "Vidro", "Eletrônico")
}
