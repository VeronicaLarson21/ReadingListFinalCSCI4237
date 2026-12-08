package com.example.readinglist
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object BookRepository{
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
    private fun userRef(child: String): DatabaseReference {
        val uid = auth.currentUser?.uid ?: error("User is not signed in")
        return db.getReference("users").child(uid).child(child)
    }



    suspend fun addToTbr(book: Book) {
        val ref = userRef("tbr").push()
        ref.setValue(book.toDB()).await()
    }

    suspend fun addLoggedBook(loggedBook: LoggedBook) {
        val ref = userRef("logged").push()
        ref.setValue(loggedBook.toDB()).await()
    }


    fun observeTbr(): Flow<List<Book>> =
        observeList("tbr") { it.getValue(BookDB::class.java)?.toBook() }

    fun observeLoggedBooks(): Flow<List<LoggedBook>> =
        observeList("logged") { it.getValue(LoggedBookDB::class.java)?.toLoggedBook() }

    private fun <T> observeList(
        child: String,
        map: (DataSnapshot) -> T?
    ): Flow<List<T>> = callbackFlow {
        val ref = userRef(child)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { runCatching { map(it) }.getOrNull() })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}