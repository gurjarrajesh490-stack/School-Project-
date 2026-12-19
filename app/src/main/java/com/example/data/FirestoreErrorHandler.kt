package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String
) {
    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }
    val payload = JSONObject().apply {
        put("error", exception.message ?: exception.javaClass.simpleName)
        put("operationType", operationType.name)
        put("path", path)
        put("authUserId", currentUser?.uid ?: "unauthenticated")
        put("authEmail", currentUser?.email ?: "")
    }
    Log.e("FirestoreError", payload.toString(), exception)
}
