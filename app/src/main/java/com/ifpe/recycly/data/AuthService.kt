package com.ifpe.recycly.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

object AuthService {
    data class User(val id: String, val name: String, val email: String)

    sealed interface AuthResult {
        data class Success(val user: User) : AuthResult
        data class Error(val message: String) : AuthResult
    }

    private val auth get() = FirebaseAuth.getInstance()

    fun currentUser(): User? = auth.currentUser?.let {
        User(it.uid, it.displayName.orEmpty(), it.email.orEmpty())
    }

    suspend fun register(name: String, emailInput: String, password: String): AuthResult {
        val cleanName = name.trim()
        val email = emailInput.trim().lowercase()
        if (cleanName.length < 2) return AuthResult.Error("Informe seu nome completo.")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return AuthResult.Error("Informe um e-mail válido.")
        if (password.length < 8) return AuthResult.Error("A senha precisa ter pelo menos 8 caracteres.")
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return AuthResult.Error("Não foi possível criar sua conta.")
            firebaseUser.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()).await()
            UserService.create(UserProfile(firebaseUser.uid, cleanName, email))
            AuthResult.Success(User(firebaseUser.uid, cleanName, email))
        } catch (error: Exception) {
            AuthResult.Error(error.toFirebaseMessage())
        }
    }

    suspend fun login(emailInput: String, password: String): AuthResult {
        val email = emailInput.trim().lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return AuthResult.Error("Informe um e-mail válido.")
        if (password.isBlank()) return AuthResult.Error("Informe sua senha.")
        return try {
            val user = auth.signInWithEmailAndPassword(email, password).await().user
                ?: return AuthResult.Error("Não foi possível entrar na conta.")
            AuthResult.Success(User(user.uid, user.displayName.orEmpty(), user.email.orEmpty()))
        } catch (error: Exception) {
            AuthResult.Error(error.toFirebaseMessage())
        }
    }

    fun logout() = auth.signOut()

    suspend fun updateDisplayName(name: String) {
        auth.currentUser?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build())?.await()
    }

    private fun Exception.toFirebaseMessage(): String = when {
        message.orEmpty().contains("email address is already", true) -> "Este e-mail já está cadastrado."
        message.orEmpty().contains("password is invalid", true) || message.orEmpty().contains("no user record", true) || message.orEmpty().contains("invalid credential", true) -> "E-mail ou senha incorretos."
        message.orEmpty().contains("network", true) -> "Sem conexão. Verifique sua internet e tente novamente."
        else -> message?.substringAfter(": ") ?: "Não foi possível concluir a operação. Tente novamente."
    }
}
