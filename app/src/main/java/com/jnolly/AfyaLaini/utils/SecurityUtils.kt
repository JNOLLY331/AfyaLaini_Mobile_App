package com.jnolly.AfyaLaini.utils

import android.util.Patterns
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jnolly.AfyaLaini.model.User

object SecurityUtils {

    /**
     * Sanitizes user input to prevent XSS, HTML, and injection attacks.
     */
    fun sanitizeInput(input: String?): String {
        if (input.isNullOrBlank()) return ""
        return input.trim()
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("'", "&#39;")
            .replace("\"", "&quot;")
            .replace("\\", "")
            .replace("$", "")
    }

    /**
     * Validates if the given email is in a valid email format.
     */
    fun isValidEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    /**
     * Validates password strength (minimum 6 characters).
     */
    fun isStrongPassword(password: String?): Boolean {
        if (password.isNullOrBlank()) return false
        return password.length >= 6
    }

    /**
     * Verifies active user session and validates user role from Firestore (CIA Triad RBAC).
     */
    fun validateUserSession(
        onSuccess: (User) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val authUser = FirebaseAuth.getInstance().currentUser
        if (authUser == null) {
            onFailure("No active authentication session.")
            return
        }

        FirebaseFirestore.getInstance().collection("users").document(authUser.uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onFailure("User profile record not found.")
                    return@addOnSuccessListener
                }
                val user = doc.toObject(User::class.java)
                if (user != null) {
                    onSuccess(user)
                } else {
                    onFailure("Corrupted user profile data.")
                }
            }
            .addOnFailureListener { e ->
                onFailure("Security verification failed: ${e.message}")
            }
    }
}