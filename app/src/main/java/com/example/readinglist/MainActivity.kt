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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.readinglist.ui.theme.ReadingListTheme
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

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
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf(LoggedBookInput()) }
    var error by remember { mutableStateOf<String?>(null) }

    LogBookChild(
        input = input,
        onInputChange = { input = it },
        error = error,
        onSubmit = {
            scope.launch {
                runCatching { BookRepository.addLoggedBook(input.toLoggedBook()) }
                    .onSuccess { input = LoggedBookInput(); error = null }
                    .onFailure { error = it.message }
            }
        }
    )
}

@Composable
fun LogBookChild(
    input: LoggedBookInput,
    onInputChange: (LoggedBookInput) -> Unit,
    error: String?,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BookFields(
            input = input.book,
            onInputChange = { onInputChange(input.copy(book = it)) }
        )
        OutlinedTextField(
            input.rating, { onInputChange(input.copy(rating = it)) },
            label = { Text("Rating (0–5)") },
            isError = input.rating.isNotEmpty() && input.parsedRating == null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            input.dateFinished, { onInputChange(input.copy(dateFinished = it)) },
            label = { Text("Date finished (YYYY-MM-DD)") },
            isError = input.parsedDate == null,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            input.notes, { onInputChange(input.copy(notes = it)) },
            label = { Text("Notes") }, modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onSubmit,
            enabled = input.isValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log book") }
    }
}

//Add books to TBR list
@Composable
fun AddToTBRScreen(){
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf(BookInput()) }
    var error by remember { mutableStateOf<String?>(null) }

    AddToTBRChild(
        input = input,
        onInputChange = { input = it },
        error = error,
        onSubmit = {
            scope.launch {
                runCatching { BookRepository.addToTbr(input.toBook()) }
                    .onSuccess { input = BookInput(); error = null }
                    .onFailure { error = it.message }
            }
        }
    )
}

@Composable
fun AddToTBRChild(
    input: BookInput,
    onInputChange: (BookInput) -> Unit,
    error: String?,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BookFields(input, onInputChange)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onSubmit,
            enabled = input.isValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add to TBR") }
    }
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

private fun launchScanner(
    context: Context,
    onIsbn: (String) -> Unit,
    onNotIsbn: () -> Unit,
    onError: () -> Unit
) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13)
        .enableAutoZoom()
        .build()

    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val value = barcode.rawValue
            if (value != null && (value.startsWith("978") || value.startsWith("979"))) {
                onIsbn(value)
            } else {
                onNotIsbn()
            }
        }
        .addOnFailureListener { onError() }
    // no cancel listener needed: the user backing out just leaves you on the scan screen
}

//Scan barcode
@Composable
fun BarcodeScreen(){
    val context = LocalContext.current
    var isbn by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }


    val current = isbn
    if (current == null) {
        BarcodeChild(
            message = message,
            onScanClick = {
                message = null
                launchScanner(
                    context = context,
                    onIsbn = { isbn = it },
                    onNotIsbn = { message = "That doesn't look like a book barcode" },
                    onError = { message = "Scan failed, try again" }
                )
            }
        )
    } else {
        ISBNUseScreen(
            isbn = current,
            onScanAgain = { isbn = null }
        )
    }
}

@Composable
fun BarcodeChild(
    message: String?,
    onScanClick: () -> Unit
){
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = onScanClick) { Text("Scan a book") }
        if (message != null) {
            Spacer(Modifier.height(16.dp))
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}

sealed interface LookupState {
    data object Loading : LookupState
    data class Found(val book: Book) : LookupState
    data object NotFound : LookupState
    data object Error : LookupState
}

@Composable
fun ISBNUseScreen(
    isbn: String,
    onScanAgain: () -> Unit
) {
    var state by remember(isbn) { mutableStateOf<LookupState>(LookupState.Loading) }

//    LaunchedEffect(isbn) {
//        state = LookupState.Loading
//        state = try {
//            repository.lookup(isbn)
//                ?.let { LookupState.Found(it) }
//                ?: LookupState.NotFound
//        } catch (e: CancellationException) {
//            throw e   // don't swallow cancellation
//        } catch (e: Exception) {
//            LookupState.Error
//        }
//    }

    ISBNUseChild(
        isbn = isbn,
        state = state,
        onScanAgain = onScanAgain
    )
}

@Composable
fun ISBNUseChild(
    isbn: String,
    state: LookupState,
    onScanAgain: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
//        when (state) {
//            LookupState.Loading -> CircularProgressIndicator()
//            is LookupState.Found -> {
//                Text(state.book.title, style = MaterialTheme.typography.headlineSmall)
//                // author, cover, etc.
//            }
//            LookupState.NotFound -> Text("No book found for $isbn")
//            LookupState.Error -> Text("Lookup failed")
//        }
        Text(isbn)

        Spacer(Modifier.height(24.dp))
        Button(onClick = onScanAgain) { Text("Scan another") }
    }
}

//View TBR list
@Composable
fun ViewTBRScreen(){
    val flow = remember { BookRepository.observeTbr().catch { emit(emptyList()) } }
    val books by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    ViewTBRChild(books)
}

@Composable
fun ViewTBRChild(
    books: List<Book>
){
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(books){currentBook ->
            BookCard(
                book = currentBook,
                modifier=Modifier
                    .padding(10.dp)
                    .width(240.dp)
                    .fillMaxHeight()
            )
        }
    }
}

//View logged books
@Composable
fun ViewLoggedScreen(){
    val flow = remember { BookRepository.observeLoggedBooks().catch { emit(emptyList()) } }
    val logged by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    ViewLoggedChild(logged)
}

@Composable
fun ViewLoggedChild(
    books: List<LoggedBook>
){
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(books){currentBook ->
            LoggedBookCard(
                loggedbook = currentBook,
                modifier=Modifier
                    .padding(10.dp)
                    .width(240.dp)
                    .fillMaxHeight()
            )
        }
    }
}

//All the fields for the book, this is reused across logged and TBR
@Composable
fun BookFields(
    input: BookInput,
    onInputChange: (BookInput) -> Unit
) {
    val fill = Modifier.fillMaxWidth()
    OutlinedTextField(
        input.title, { onInputChange(input.copy(title = it)) },
        label = { Text("Title") }, modifier = fill
    )
    OutlinedTextField(
        input.author, { onInputChange(input.copy(author = it)) },
        label = { Text("Author") }, modifier = fill
    )
    OutlinedTextField(
        input.genre, { onInputChange(input.copy(genre = it)) },
        label = { Text("Genre") }, modifier = fill
    )
    OutlinedTextField(
        input.length, { onInputChange(input.copy(length = it.filter(Char::isDigit))) },
        label = { Text("Length (pages)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = fill
    )
    OutlinedTextField(
        input.description, { onInputChange(input.copy(description = it)) },
        label = { Text("Description") }, modifier = fill
    )
    OutlinedTextField(
        input.cover, { onInputChange(input.copy(cover = it)) },
        label = { Text("Cover image URL") }, modifier = fill
    )
}

