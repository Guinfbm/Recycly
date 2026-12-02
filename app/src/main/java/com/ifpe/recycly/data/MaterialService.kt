package com.ifpe.recycly.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object MaterialService {
    private val materials get() = FirebaseFirestore.getInstance().collection("materials")

    suspend fun list(): List<Material> = materials.get().await().documents.mapNotNull { doc ->
        val id = (doc.getLong("id") ?: doc.id.hashCode().toLong()).toInt()
        Material(
            id = id,
            tipo = doc.getString("tipo").orEmpty(),
            descricao = doc.getString("descricao").orEmpty(),
            quantidade = doc.getString("quantidade").orEmpty(),
            bairro = doc.getString("bairro").orEmpty(),
            cidade = doc.getString("cidade").orEmpty(),
            distancia = doc.getString("distancia").orEmpty(),
            tempo = doc.getString("tempo").orEmpty(),
            categoria = doc.getString("categoria").orEmpty(),
            usuario = doc.getString("usuario").orEmpty(),
            avatar = doc.getString("avatar").orEmpty(),
            contato = doc.getString("contato").orEmpty(),
            endereco = doc.getString("endereco").orEmpty(),
            latitude = doc.getDouble("latitude"),
            longitude = doc.getDouble("longitude"),
            coletado = doc.getBoolean("coletado") ?: false,
            documentId = doc.id,
            ownerId = doc.getString("ownerId").orEmpty(),
            collectedBy = doc.getString("collectedBy").orEmpty()
        )
    }

    suspend fun create(material: Material, ownerId: String, displayName: String) {
        val ref = materials.document()
        ref.set(mapOf(
            "id" to material.id, "tipo" to material.tipo, "descricao" to material.descricao,
            "quantidade" to material.quantidade, "bairro" to material.bairro, "cidade" to material.cidade,
            "distancia" to material.distancia, "tempo" to material.tempo, "categoria" to material.categoria,
            "usuario" to displayName, "avatar" to displayName.take(2).uppercase(),
            "contato" to material.contato, "endereco" to material.endereco,
            "latitude" to material.latitude, "longitude" to material.longitude,
            "coletado" to false, "ownerId" to ownerId, "collectedBy" to "",
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )).await()
    }

    suspend fun delete(material: Material, requesterId: String) {
        require(material.ownerId == requesterId && material.documentId.isNotBlank()) { "Você só pode apagar suas próprias publicações." }
        materials.document(material.documentId).delete().await()
    }

    suspend fun collect(material: Material, requesterId: String) {
        require(material.ownerId != requesterId) { "Você não pode coletar seu próprio material." }
        require(!material.coletado && material.documentId.isNotBlank()) { "Este material não está mais disponível." }
        materials.document(material.documentId).update(mapOf("coletado" to true, "collectedBy" to requesterId)).await()
    }
}
