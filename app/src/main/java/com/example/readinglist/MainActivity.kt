package com.example.readinglist

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.readinglist.ui.theme.ReadingListTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReadingListTheme {
                AppNavigationScreen()
            }
        }
    }
}

@Composable
fun AppNavigationScreen() {
    val navController = rememberNavController()

    NavHost(
        navController=navController,
        startDestination="loginScreen"
    ) {
        composable("loginScreen") {
            LoginScreen(
                onLoginClick = { navController.navigate("mainScreen") },
                onSignUpClick = {navController.navigate("signUp")}
            )
        }

        composable("signUp"){
            SignUpScreen(
                onSignUpClick = {navController.navigate("loginScreen")}
            )
        }

        composable("mainScreen"){
            MainScreen(
                onAddTBRClick = {navController.navigate("addTBR")},
                onLogClick = {navController.navigate("addLog")},
                onViewTBRClick = {navController.navigate("viewTBR")},
                onViewLogClick = {navController.navigate("viewLog")},
                onBarcodeClick = {navController.navigate("barcodeScan")},
                onImportDataClick = {navController.navigate("importData")}
            )
        }

        composable("addTBR"){
            AddToTBRScreen()
        }

        composable("addLog"){
            LogBookScreen()
        }

        composable("viewTBR"){
            ViewTBRScreen()
        }

        composable("viewLog"){
            ViewLoggedScreen()
        }

        composable("importData"){
            ImportDataScreen()
        }

        composable("barcodeScan"){
            BarcodeScreen()
        }

    }
}
//Login
@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit
){
    val emailState = rememberTextFieldState()
    val passwordState = rememberTextFieldState()
    val context = LocalContext.current
    val prefs = remember {context.getSharedPreferences("savedVals",Context.MODE_PRIVATE)}
    var isLoading by remember {mutableStateOf(false)}
    val scope = rememberCoroutineScope()
    val isFormValid = emailState.text.toString().isNotBlank() && emailState.text.toString().isNotBlank() && !isLoading

    fun loadUpdate(x: Boolean){
        isLoading = x
    }

    LoginChild(emailState,passwordState,onLoginClick,onSignUpClick,isLoading,::loadUpdate,scope,prefs,isFormValid)
}


@Composable
fun LoginChild(
    emailState: TextFieldState,
    passwordState: TextFieldState,
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit,
    isLoading: Boolean,
    loadingUpdate: (Boolean) -> Unit,
    scope: CoroutineScope,
    prefs: SharedPreferences,
    isFormValid: Boolean
){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row() {
            // TEXT MUST BE TRANSLATED
            Text("Login", fontSize = 40.sp)
        }
        Row() {
            Spacer(modifier = Modifier.height(20.dp))
        }
        Row() {
            // TEXT MUST BE TRANSLATED
            TextField(
                modifier = Modifier.padding(10.dp),
                state = emailState,
                placeholder = { Text("Enter Email") }
            )
        }
        Row() {
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row {
            // TEXT MUST BE TRANSLATED
            BasicSecureTextField(
                state = passwordState,
                textObfuscationMode = TextObfuscationMode.RevealLastTyped,
                modifier = Modifier
                    .padding(6.dp),
                decorator = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                        value = passwordState.text.toString(),
                        innerTextField = innerTextField,
                        enabled = true,
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        label = { Text("Enter Password") },
                        colors = TextFieldDefaults.colors(),
                        contentPadding = TextFieldDefaults.contentPaddingWithoutLabel()
                    )
                }
            )
        }
        Row(){
            //TEXT MUST BE TRANSLATED
            Button(onClick = {
                loadingUpdate(true)
                scope.launch {
                    try{
                        val cleanEmail = emailState.text.toString().trim()
                        AuthRepository.login(cleanEmail,passwordState.text.toString())
                        prefs.edit{putString("username", cleanEmail)}
                        onLoginClick()
                    } catch(e: Exception){
                        throw e
                    } finally{
                        loadingUpdate(false)
                    }
                }
            }, enabled = isFormValid, modifier = Modifier.fillMaxWidth()
            ) { Text("Login", fontSize = 35.sp) }
        }
        Row(){
            if(isLoading){
                CircularProgressIndicator()
            }
        }
        Row(){
            //TEXT MUST BE TRANSLATED
            Button(onClick = {
                onSignUpClick()
            }
            ) { Text("Register", fontSize = 35.sp) }
        }
        //REMOVE AT END
        Row(){
            Button(onClick={onLoginClick()}){
                Text("Lazy Dev Button")
            }
        }
    }
}
@Composable
fun SignUpScreen(
    onSignUpClick: () -> Unit
){
    val emailState = rememberTextFieldState()
    val passwordState = rememberTextFieldState()
    val context = LocalContext.current
    val prefs = remember {context.getSharedPreferences("savedVals",Context.MODE_PRIVATE)}
    var isLoading by remember {mutableStateOf(false)}
    val scope = rememberCoroutineScope()
    val isFormValid = emailState.text.toString().isNotBlank() && emailState.text.toString().isNotBlank() && !isLoading

    fun loadUpdate(x: Boolean){
        isLoading = x
    }

    SignUpChild(onSignUpClick,emailState,passwordState,isLoading,::loadUpdate,scope,prefs,isFormValid)
}

@Composable
fun SignUpChild(
    onSignUpClick: () -> Unit,
    emailState: TextFieldState,
    passwordState: TextFieldState,
    isLoading: Boolean,
    loadingUpdate: (Boolean) -> Unit,
    scope: CoroutineScope,
    prefs: SharedPreferences,
    isFormValid: Boolean
){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row() {
            // TEXT MUST BE TRANSLATED
            Text("Login", fontSize = 40.sp)
        }
        Row() {
            Spacer(modifier = Modifier.height(20.dp))
        }
        Row() {
            // TEXT MUST BE TRANSLATED
            TextField(
                modifier = Modifier.padding(10.dp),
                state = emailState,
                placeholder = { Text("Enter Email") },
                enabled = !isLoading
            )
        }
        Row() {
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row {
            // TEXT MUST BE TRANSLATED
            BasicSecureTextField(
                state = passwordState,
                textObfuscationMode = TextObfuscationMode.RevealLastTyped,
                modifier = Modifier
                    .padding(6.dp),
                decorator = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                        value = passwordState.text.toString(),
                        innerTextField = innerTextField,
                        enabled = !isLoading,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        interactionSource = remember {MutableInteractionSource()},
                        label = { Text("Enter Password") },
                        colors = TextFieldDefaults.colors(),
                        contentPadding = TextFieldDefaults.contentPaddingWithoutLabel()
                    )
                }
            )
        }
        Row(){
            //TEXT MUST BE TRANSLATED
            Button(onClick = {
                loadingUpdate(true)
                scope.launch {
                    try{
                        val cleanEmail = emailState.text.toString().trim()
                        AuthRepository.register(cleanEmail,passwordState.text.toString())
                        prefs.edit{putString("username", cleanEmail)}
                        onSignUpClick()
                    } catch(e: Exception){
                        throw e
                    } finally{
                        loadingUpdate(false)
                    }
                }
            }, enabled = isFormValid, modifier = Modifier.fillMaxWidth()
            ) { Text("Register and return to login", fontSize = 35.sp) }
        }
        Row(){
            if(isLoading){
                CircularProgressIndicator()
            }
        }

    }
}

//Main screen where you navigate from
@Composable
fun MainScreen(
    onAddTBRClick: () -> Unit,
    onLogClick: () -> Unit,
    onViewTBRClick: () -> Unit,
    onViewLogClick: () -> Unit,
    onBarcodeClick: () -> Unit,
    onImportDataClick: () -> Unit
){
    MainChild(onAddTBRClick,
    onLogClick,
    onViewTBRClick,
    onViewLogClick,
    onBarcodeClick,
    onImportDataClick)
}

@Composable
fun MainChild(
    onAddTBRClick: () -> Unit,
    onLogClick: () -> Unit,
    onViewTBRClick: () -> Unit,
    onViewLogClick: () -> Unit,
    onBarcodeClick: () -> Unit,
    onImportDataClick: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(){
            // TEXT MUST BE TRANSLATED
            Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
        }
        Row() {
            Column() {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onLogClick) {
                        // TEXT MUST BE TRANSLATED
                        Text("Log a Book")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onViewLogClick) {
                        // TEXT MUST BE TRANSLATED
                        Text("View Your Log")
                    }
                }
                Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                Button(onClick = onBarcodeClick) {
                    // TEXT MUST BE TRANSLATED
                    Text("Scan a Barcode")
                }
            }
            }
            Column() {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onAddTBRClick) {
                        // TEXT MUST BE TRANSLATED
                        Text("Add a Book To Your TBR")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onViewTBRClick) {
                        // TEXT MUST BE TRANSLATED
                        Text("View Your TBR List")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onImportDataClick) {
                        // TEXT MUST BE TRANSLATED
                        Text("Import Data")
                    }
                }
            }
        }
    }

}

//Log books
@Composable
fun LogBookScreen(){
    LogBookChild()
}

@Composable
fun LogBookChild(){
    Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
}

//Add books to TBR list
@Composable
fun AddToTBRScreen(){
    AddToTBRChild()
}

@Composable
fun AddToTBRChild(){
    Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
}

//Import data from a CSV file
@Composable
fun ImportDataScreen(){
    ImportDataChild()
}

@Composable
fun ImportDataChild(){
    Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
}

//Scan barcode
@Composable
fun BarcodeScreen(){
    BarcodeChild()
}

@Composable
fun BarcodeChild(){
    Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
}

//View TBR list
@Composable
fun ViewTBRScreen(){
    ViewTBRChild()
}

@Composable
fun ViewTBRChild(){
}

//View logged books
@Composable
fun ViewLoggedScreen(){
    ViewLoggedChild()
}

@Composable
fun ViewLoggedChild(){
    Text("Welcome to your reading destination!",style = MaterialTheme.typography.headlineMedium)
}


