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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.time.LocalDate


class BookManager {
}

data class Book (
    val title: String,
    val author: String,
    val genre: String,
    val length: Int,
    val description: String,
    val cover: String
)
data class LoggedBook (
    val book: Book,
    val rating: Double,
    val notes: String,
    val dateFinished: LocalDate
)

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
                    Text(
                        text = book.title,
                        fontSize = 20.sp
                    )
                }
                if(book.author != "null") {
                    Text(
                        text = book.author,
                        fontSize = 15.sp
                    )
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
                    Text(
                        text = loggedbook.book.title,
                        fontSize = 20.sp
                    )
                }
                if(loggedbook.book.author != "null") {
                    Text(
                        text = loggedbook.book.author,
                        fontSize = 15.sp
                    )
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

