package com.ifpe.recycly.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val id: String,
    val nome: String,
    val email: String,
    val telefone: String = "",
    val cidade: String = "",
    val bairro: String = "",
    val sobreMim: String = "",
    val postados: List<Int> = emptyList(),
    val coletados: List<Int> = emptyList()
)

object UserService {
    private val users get() = FirebaseFirestore.getInstance().collection("users")

    suspend fun create(profile: UserProfile) {
        users.document(profile.id).set(profile).await()
    }

    suspend fun load(id: String, name: String, email: String): UserProfile {
        val snapshot = users.document(id).get().await()
        val saved = snapshot.toObject(UserProfile::class.java)
        if (saved != null) return saved
        return UserProfile(id, name, email).also { create(it) }
    }

    suspend fun save(profile: UserProfile): UserProfile {
        val cleaned = profile.copy(
            nome = profile.nome.trim(), cidade = profile.cidade.trim(),
            bairro = profile.bairro.trim(), sobreMim = profile.sobreMim.trim()
        )
        users.document(cleaned.id).set(cleaned).await()
        return cleaned
    }
}
