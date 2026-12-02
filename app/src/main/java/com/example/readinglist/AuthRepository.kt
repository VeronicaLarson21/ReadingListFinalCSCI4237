package com.example.readinglist
import com.google.firebase.auth.*
import com.google.firebase.Firebase
import kotlinx.coroutines.tasks.await

object AuthRepository{
    private val auth = Firebase.auth

    suspend fun login(email: String, password: String): FirebaseUser?{
        val authResult = auth.signInWithEmailAndPassword(email,password).await()
        return authResult.user
    }

    suspend fun register(email: String, password: String): FirebaseUser?{
        val authResult = auth.createUserWithEmailAndPassword(email,password).await()
        return authResult.user
    }

    fun logout(){
        auth.signOut()
    }


}