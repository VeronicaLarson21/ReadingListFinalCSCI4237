package com.example.readinglist


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.time.LocalDate


class BookManager {
    val okHttpClient: OkHttpClient

    init{
        val builder=OkHttpClient.Builder()
        val loggingInterceptor= HttpLoggingInterceptor()
        loggingInterceptor.level= HttpLoggingInterceptor.Level.BODY
        builder.addInterceptor(loggingInterceptor)
        okHttpClient=builder.build()
    }
    suspend fun retrieveISBN(
        isbn: String?
    ): Book = withContext(Dispatchers.IO)
    {
        var title: String? = ""
        var author: String? = ""
        var length: Int? = 0
        var cover: String = ""
        var coverKey: String? = ""
        val dummyOutput = Book("","","",0,"","")
        val requestInit= Request.Builder()
            .url(url = "https://openlibrary.org/isbn/$isbn.json")
            .get()
            .build()

        val responseInit: Response =okHttpClient.newCall(requestInit).execute()
        val responseInitBody= responseInit.body.string()
        if (responseInit.isSuccessful && !responseInitBody.isNullOrEmpty()){
            val jsonInit= JSONObject(responseInitBody)
            val authorKey = jsonInit.optJSONArray("authors")?.optJSONObject(0)?.optString("key")
            val requestAuthor= Request.Builder()
                .url(url = "https://openlibrary.org$authorKey.json")
                .get()
                .build()
            val responseAuthor: Response = okHttpClient.newCall(requestAuthor).execute()
            val responseAuthorBody = responseAuthor.body.string()
            if(responseAuthor.isSuccessful && !responseAuthorBody.isNullOrEmpty()) {
                val jsonAuthor = JSONObject(responseAuthorBody)
                author=jsonAuthor.optString("personal_name").ifEmpty{jsonAuthor.optString("name")}
            }

            title=jsonInit.optString("title").ifEmpty { jsonInit.optString("work_title") }

            length = jsonInit.optInt("number_of_pages")
            coverKey = jsonInit.optJSONArray("covers")?.optString(0)
            cover = "https://covers.openlibrary.org/b/id/$coverKey-L.jpg"

            val output = Book(title, author, "", length, "", cover)



            return@withContext output
        }else{
            return@withContext dummyOutput
        }
    }
    suspend fun retrieveSearch(
        query: String?
    ): List<Book> = withContext(Dispatchers.IO)
    {

        val dummyOutput = Book("","","",0,"","")
        val requestInit= Request.Builder()
            .url(url = "https://openlibrary.org/search.json?q=$query")
            .get()
            .build()

        val responseInit: Response = okHttpClient.newCall(requestInit).execute()
        val responseInitBody= responseInit.body.string()
        if (responseInit.isSuccessful && !responseInitBody.isNullOrEmpty()){
            val jsonInit= JSONObject(responseInitBody)
            val books = mutableListOf<Book>()
            val docs = jsonInit.getJSONArray("docs")
            val numFound  = jsonInit.getInt("numFound")
            var count = 0
            count = if(numFound>=10){
                10
            }else{
                numFound
            }
            for(i in 0..count){
                val currDoc = docs.getJSONObject(i)
                val title: String? = currDoc.optString("title")
                val author: String? = currDoc.optString("author_name")
                val book = Book(title,author,"",0,"","")
                books.add(book)
            }




            return@withContext books
        }else{
            return@withContext listOf()
        }
    }
}



data class Book (
    val title: String?,
    val author: String?,
    val genre: String,
    val length: Int?,
    val description: String,
    val cover: String
)
data class LoggedBook (
    val book: Book,
    val rating: Double,
    val notes: String,
    val dateFinished: LocalDate
)

//firebase needs models w/ default constructors

data class BookDB(
    val title: String? = "",
    val author: String? = "",
    val genre: String = "",
    val length: Int? = 0,
    val description: String = "",
    val cover: String = ""
)

//Date finished is a string
data class LoggedBookDB(
    val book: BookDB = BookDB(),
    val rating: Double = 0.0,
    val notes: String = "",
    val dateFinished: String = ""
)

fun Book.toDB() = BookDB(title, author, genre, length, description, cover)
fun BookDB.toBook() = Book(title, author, genre, length, description, cover)

fun Book.toInput() = BookInput(
    title = title,
    author = author,
    genre = genre,
    length = if (length!! > 0) length.toString() else "",  // blank instead of "0" so it's obvious it needs filling in
    description = description,
    cover = cover
)

fun LoggedBook.toDB() = LoggedBookDB(book.toDB(), rating, notes, dateFinished.toString())
fun LoggedBookDB.toLoggedBook() = LoggedBook(
    book = book.toBook(),
    rating = rating,
    notes = notes,
    dateFinished = runCatching { LocalDate.parse(dateFinished) }.getOrDefault(LocalDate.now())
)

//makes it easier to track inputs

data class BookInput(
    val title: String? = "",
    val author: String? = "",
    val genre: String = "",
    val length: String = "",
    val description: String = "",
    val cover: String = ""
) {
    val isValid: Boolean
        get() = title?.isNotBlank() == true && author?.isNotBlank() == true && length.toIntOrNull() != null

    fun toBook() = Book(
        title?.trim(), author?.trim(), genre.trim(),
        length.toInt(), description.trim(), cover.trim()
    )
}

data class LoggedBookInput(
    val book: BookInput = BookInput(),
    val rating: String = "",
    val notes: String = "",
    val dateFinished: String = LocalDate.now().toString()
) {
    val parsedRating: Double? get() = rating.toDoubleOrNull()?.takeIf { it in 0.0..5.0 }
    val parsedDate: LocalDate? get() = runCatching { LocalDate.parse(dateFinished) }.getOrNull()

    val isValid: Boolean
        get() = book.isValid && parsedRating != null && parsedDate != null

    fun toLoggedBook() = LoggedBook(book.toBook(), parsedRating!!, notes.trim(), parsedDate!!)
}

@Composable
fun BookCard(
    book: Book,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(5.dp))

            Column(
                verticalArrangement = Arrangement.Center
            ) {
                if(book.cover != "null") {
                    AsyncImage(
                        model = book.cover,
                        contentDescription = "Book Cover"
                    )
                }
                if(book.title != "null") {
                    book.title?.let {
                        Text(
                            text = it,
                            fontSize = 20.sp
                        )
                    }
                }
                if(book.author != "null") {
                    book.author?.let {
                        Text(
                            text = it,
                            fontSize = 15.sp
                        )
                    }
                }
                if(book.genre != "null") {
                    Text(
                        text = book.genre,
                        fontSize = 12.sp
                    )
                }
                if(book.length != 0) {
                    Text(
                        text = (book.length).toString(),
                        fontSize = 12.sp
                    )
                }
                if(book.description != "null") {
                    Text(
                        text = book.description,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LoggedBookCard(
    loggedbook: LoggedBook,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(5.dp))

            Column(
                verticalArrangement = Arrangement.Center
            ) {
                if(loggedbook.book.cover != "null") {
                    AsyncImage(
                        model = loggedbook.book.cover,
                        contentDescription = "Book Cover"
                    )
                }
                if(loggedbook.book.title != "null") {
                    loggedbook.book.title?.let {
                        Text(
                            text = it,
                            fontSize = 20.sp
                        )
                    }
                }
                if(loggedbook.book.author != "null") {
                    loggedbook.book.author?.let {
                        Text(
                            text = it,
                            fontSize = 15.sp
                        )
                    }
                }
                if(loggedbook.book.genre != "null") {
                    Text(
                        text = loggedbook.book.genre,
                        fontSize = 12.sp
                    )
                }
                if(loggedbook.book.length != -1) {
                    Text(
                        text = (loggedbook.book.length).toString(),
                        fontSize = 12.sp
                    )
                }
                if(loggedbook.book.description != "null") {
                    Text(
                        text = loggedbook.book.description,
                        fontSize = 12.sp
                    )
                }
//                    val rating: Double,
//                    val notes: String,
//                    val dateFinished: LocalDate
                if(loggedbook.rating != -1.0){
                    Text(
                        text = loggedbook.rating.toString(),
                        fontSize = 12.sp
                    )
                }
                if(loggedbook.notes != "null"){
                    Text(
                        text = loggedbook.rating.toString(),
                        fontSize = 12.sp
                    )
                }
                if(loggedbook.dateFinished != LocalDate.of(1900,4,7)){
                    Text(
                        text = loggedbook.dateFinished.toString(),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

