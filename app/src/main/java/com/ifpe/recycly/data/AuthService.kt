package com.ifpe.recycly.data

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom

/** Temporary local auth store; replace internals with Firebase Auth/Firestore later. */
object AuthService {
    private const val PREFS = "recycly_local_auth"
    private const val ITERATIONS = 120_000

    sealed interface AuthResult {
        data class Success(val name: String, val email: String) : AuthResult
        data class Error(val message: String) : AuthResult
    }

    fun currentUser(context: Context): Pair<String, String>? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val email = prefs.getString("session_email", null) ?: return null
        val name = prefs.getString("user_name", "") ?: ""
        return name to email
    }

    suspend fun register(context: Context, name: String, emailInput: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val email = emailInput.trim().lowercase()
        if (name.trim().length < 2) return@withContext AuthResult.Error("Informe seu nome completo.")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return@withContext AuthResult.Error("Informe um e-mail válido.")
        if (password.length < 8) return@withContext AuthResult.Error("A senha precisa ter pelo menos 8 caracteres.")

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.contains("user_email")) return@withContext AuthResult.Error("Já existe uma conta local. Entre com seu e-mail ou saia da conta atual.")
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val hash = passwordHash(password, salt)
        prefs.edit()
            .putString("user_name", name.trim())
            .putString("user_email", email)
            .putString("password_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("password_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            .putString("session_email", email)
            .apply()
        AuthResult.Success(name.trim(), email)
    }

    suspend fun login(context: Context, emailInput: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val email = emailInput.trim().lowercase()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("user_email", null)
        val saltText = prefs.getString("password_salt", null)
        val hashText = prefs.getString("password_hash", null)
        if (savedEmail == null || saltText == null || hashText == null || email != savedEmail) {
            return@withContext AuthResult.Error("E-mail ou senha incorretos.")
        }
        val expected = Base64.decode(hashText, Base64.NO_WRAP)
        val actual = passwordHash(password, Base64.decode(saltText, Base64.NO_WRAP))
        if (!MessageDigest.isEqual(expected, actual)) return@withContext AuthResult.Error("E-mail ou senha incorretos.")
        prefs.edit().putString("session_email", email).apply()
        AuthResult.Success(prefs.getString("user_name", "") ?: "", email)
    }

    suspend fun logout(context: Context) = withContext(Dispatchers.IO) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("session_email").apply()
    }

    suspend fun updateDisplayName(context: Context, name: String) = withContext(Dispatchers.IO) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("user_name", name.trim()).apply()
    }

    private fun passwordHash(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        var result = digest.digest(salt + password.toByteArray(Charsets.UTF_8))
        repeat(ITERATIONS - 1) { result = digest.digest(result + salt) }
        return result
    }
}
