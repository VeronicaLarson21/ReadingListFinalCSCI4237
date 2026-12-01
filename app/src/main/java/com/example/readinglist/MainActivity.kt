package com.example.readinglist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.readinglist.ui.theme.ReadingListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReadingListTheme {

            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TestPreview() {
    ReadingListTheme {

    }
}
//Login
@Composable
fun LoginScreen(){}

@Composable
fun LoginChild(){}

//Main screen where you navigate from
@Composable
fun MainScreen(){}

@Composable
fun MainChild(){}

//Log books
@Composable
fun LogBookScreen(){}

@Composable
fun LogBookChild(){}

//Add books to TBR list
@Composable
fun AddToTBRScreen(){}

@Composable
fun AddToTBRChild(){}

//Import data from a CSV file
@Composable
fun ImportDataScreen(){}

@Composable
fun ImportDataChild(){}

//Scan barcode
@Composable
fun BarcodeScreen(){}

@Composable
fun BarcodeChild(){}

//View TBR list
@Composable
fun ViewTBRScreen(){}

@Composable
fun ViewTBRChild(){}

//View logged books
@Composable
fun ViewLoggedScreen(){}

@Composable
fun ViewLoggedChild(){}


