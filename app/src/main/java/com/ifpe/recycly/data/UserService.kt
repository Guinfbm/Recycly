package com.ifpe.recycly.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Local profile repository. Replace the persistence here with Cloud Firestore later. */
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
    private const val PREFS = "recycly_user_profile"

    suspend fun load(context: Context, id: String, name: String, email: String): UserProfile = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        UserProfile(
            id = id,
            nome = prefs.getString("nome", name) ?: name,
            email = email,
            telefone = prefs.getString("telefone", "") ?: "",
            cidade = prefs.getString("cidade", "") ?: "",
            bairro = prefs.getString("bairro", "") ?: "",
            sobreMim = prefs.getString("sobre_mim", "") ?: "",
            postados = prefs.getString("postados", "").orEmpty().split(',').mapNotNull(String::toIntOrNull),
            coletados = prefs.getString("coletados", "").orEmpty().split(',').mapNotNull(String::toIntOrNull)
        )
    }

    suspend fun save(context: Context, profile: UserProfile): UserProfile = withContext(Dispatchers.IO) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("nome", profile.nome.trim())
            .putString("telefone", profile.telefone)
            .putString("cidade", profile.cidade.trim())
            .putString("bairro", profile.bairro.trim())
            .putString("sobre_mim", profile.sobreMim.trim())
            .putString("postados", profile.postados.joinToString(","))
            .putString("coletados", profile.coletados.joinToString(","))
            .apply()
        profile.copy(nome = profile.nome.trim(), cidade = profile.cidade.trim(), bairro = profile.bairro.trim(), sobreMim = profile.sobreMim.trim())
    }
}
