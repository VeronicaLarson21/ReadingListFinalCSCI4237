package com.example.readinglist

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.readinglist.ui.theme.ReadingListTheme
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReadingListTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigationScreen()
                }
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
            BarcodeScreen(
                onChangeInput = { q ->
                    navController.navigate("changeAPIOutputScreen/${Uri.encode(q)}")
                }
            )
        }
        composable(
            "changeAPIOutputScreen/{isbn}",
            arguments = listOf(navArgument("isbn"){type =NavType.StringType})
        ){ entry ->
            val isbn = entry.arguments?.getString("isbn").orEmpty()
            ChangeAPIOutputScreen(isbn,{navController.navigate("barcodeScan")})
        }

    }
}
//Login
@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit
){

    val context = LocalContext.current
    val prefs = remember {context.getSharedPreferences("savedVals",Context.MODE_PRIVATE)}
    val usrname = prefs.getString("username","") ?: ""
    val password = prefs.getString("password","") ?: ""
    var error by remember { mutableStateOf<String?>(null) }
    val emailState = rememberTextFieldState(usrname)
    val passwordState = rememberTextFieldState(password)
    var isLoading by remember {mutableStateOf(false)}
    val scope = rememberCoroutineScope()
    val isFormValid = emailState.text.toString().isNotBlank() && passwordState.text.toString().isNotBlank() && !isLoading
    var showSaved by remember { mutableStateOf(prefs.getBoolean("remember",true)) }
    fun loadUpdate(x: Boolean){
        isLoading = x
    }


    LoginChild(error, onError={error=it},emailState,passwordState,onLoginClick,onSignUpClick,isLoading,::loadUpdate,scope,prefs,isFormValid,showSaved, onCheckChng = { on ->
        showSaved = on
        prefs.edit { putBoolean("remember", on) }
        emailState.setTextAndPlaceCursorAtEnd(if (on) usrname else "")
        passwordState.setTextAndPlaceCursorAtEnd(if (on) password else "")
        }
    )
}


@Composable
fun LoginChild(
    error: String?,
    onError: (String?) -> Unit,
    emailState: TextFieldState,
    passwordState: TextFieldState,
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit,
    isLoading: Boolean,
    loadingUpdate: (Boolean) -> Unit,
    scope: CoroutineScope,
    prefs: SharedPreferences,
    isFormValid: Boolean,
    showSaved: Boolean,
    onCheckChng: (Boolean) -> Unit
){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row() {
            // TEXT MUST BE TRANSLATED
            Text(stringResource(R.string.login_title), fontSize = 40.sp,fontWeight= FontWeight.Bold)
        }
        Row() {
            Spacer(modifier = Modifier.height(20.dp))
        }
        Row() {
            // TEXT MUST BE TRANSLATED
            TextField(
                modifier = Modifier.padding(10.dp),
                state = emailState,
                placeholder = { Text(stringResource(R.string.enter_email)) }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically,horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.remember))
            Switch(
                checked = showSaved,
                onCheckedChange = {onCheckChng(it)}
            )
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
                        label = { Text(stringResource(R.string.enter_password)) },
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
                onError(null)
                scope.launch {
                    try{
                        val cleanEmail = emailState.text.toString().trim()
                        AuthRepository.login(cleanEmail,passwordState.text.toString())
                        onLoginClick()
                    } catch(e: CancellationException) {
                        throw e
                    }catch (e: Exception){
                        onError(e.localizedMessage ?: "Login failed")
                    } finally{
                        loadingUpdate(false)
                    }
                }
            }, enabled = isFormValid, modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.login_button), fontSize = 35.sp) }
        }
        Row(){
            if(isLoading){
                CircularProgressIndicator()
            }
        }
        Row() {
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row(){
            //TEXT MUST BE TRANSLATED
            Button(onClick = {
                onSignUpClick()
            }, modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.register), fontSize = 35.sp) }
        }
        Row(){
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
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
    val confirmPasswordState = rememberTextFieldState()
    val context = LocalContext.current
    val prefs = remember {context.getSharedPreferences("savedVals",Context.MODE_PRIVATE)}
    var isLoading by remember {mutableStateOf(false)}
    val scope = rememberCoroutineScope()
    val confirmPass = passwordState.text.toString() == confirmPasswordState.text.toString()
    val isFormValid = emailState.text.toString().isNotBlank() && passwordState.text.toString().isNotBlank() && !isLoading && confirmPass
    var error by remember { mutableStateOf<String?>(null) }
    fun loadUpdate(x: Boolean){
        isLoading = x
    }

    SignUpChild(error, onError={error=it},onSignUpClick,emailState,passwordState,confirmPasswordState,isLoading,::loadUpdate,scope,prefs,isFormValid)
}

@Composable
fun SignUpChild(
    error: String?,
    onError: (String?) -> Unit,
    onSignUpClick: () -> Unit,
    emailState: TextFieldState,
    passwordState: TextFieldState,
    confirmPasswordState: TextFieldState,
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
            Text(stringResource(R.string.register_title), fontSize = 40.sp, fontWeight = FontWeight.Bold)
        }
        Row() {
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row() {
            // TEXT MUST BE TRANSLATED
            TextField(
                modifier = Modifier.padding(10.dp),
                state = emailState,
                placeholder = { Text(stringResource(R.string.enter_email)) },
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
                decorator = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                        value = passwordState.text.toString(),
                        innerTextField = innerTextField,
                        enabled = !isLoading,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        interactionSource = remember {MutableInteractionSource()},
                        label = { Text(stringResource(R.string.enter_password)) },
                        colors = TextFieldDefaults.colors(),
                        contentPadding = TextFieldDefaults.contentPaddingWithoutLabel(),
                    )
                }
            )
        }
        Row {
            // TEXT MUST BE TRANSLATED
            BasicSecureTextField(
                state = confirmPasswordState,
                textObfuscationMode = TextObfuscationMode.RevealLastTyped,
                decorator = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                        value = confirmPasswordState.text.toString(),
                        innerTextField = innerTextField,
                        enabled = !isLoading,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        interactionSource = remember {MutableInteractionSource()},
                        label = { Text(stringResource(R.string.confirm_password)) },
                        colors = TextFieldDefaults.colors(),
                        contentPadding = TextFieldDefaults.contentPaddingWithoutLabel(),
                    )
                }
            )
        }
        Row(){
            if(isLoading){
                CircularProgressIndicator()
            }
        }
        Row(){
            //TEXT MUST BE TRANSLATED
            Button(onClick = {
                loadingUpdate(true)
                onError(null)
                scope.launch {
                    try{
                        val cleanEmail = emailState.text.toString().trim()
                        AuthRepository.register(cleanEmail,passwordState.text.toString())
                        prefs.edit{putString("username", cleanEmail)}
                        prefs.edit{putString("password",passwordState.text.toString())}
                        onSignUpClick()
                    }catch(e: CancellationException) {
                        throw e
                    }catch (e: Exception){
                        onError(e.localizedMessage ?: "Sign up failed")
                    }finally{
                        loadingUpdate(false)
                    }
                }
            }, enabled = isFormValid, modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.register_and_return), fontSize = 25.sp) }
        }
        Row(){
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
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
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(){
            // TEXT MUST BE TRANSLATED
            Text(stringResource(R.string.welcome_message), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Row(){
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row() {
            Column() {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onLogClick) {
                        // TEXT MUST BE TRANSLATED
                        Text(stringResource(R.string.log_a_book), fontSize = 15.sp)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onViewLogClick) {
                        // TEXT MUST BE TRANSLATED
                        Text(stringResource(R.string.view_your_log), fontSize = 15.sp)
                    }
                }
                Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                Button(onClick = onBarcodeClick) {
                    // TEXT MUST BE TRANSLATED
                    Text(stringResource(R.string.scan_a_barcode), fontSize = 15.sp)
                }
            }
            }
            Column() {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onAddTBRClick) {
                        // TEXT MUST BE TRANSLATED
                        Text(stringResource(R.string.add_book_to_tbr), fontSize = 15.sp)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onViewTBRClick) {
                        // TEXT MUST BE TRANSLATED
                        Text(stringResource(R.string.view_tbr_list), fontSize = 15.sp)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(onClick = onImportDataClick) {
                        // TEXT MUST BE TRANSLATED
                        Text(stringResource(R.string.import_data), fontSize = 15.sp)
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
            label = { Text(stringResource(R.string.rating_label)) },
            isError = input.rating.isNotEmpty() && input.parsedRating == null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            input.dateFinished, { onInputChange(input.copy(dateFinished = it)) },
            label = { Text(stringResource(R.string.date_finished_label)) },
            isError = input.parsedDate == null,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            input.notes, { onInputChange(input.copy(notes = it)) },
            label = { Text(stringResource(R.string.notes))}, modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onSubmit,
            enabled = input.isValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.log_book)) }
    }
}

//Add books to TBR list
@Composable
fun AddToTBRScreen(
){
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


fun parseCsvLine(line: String): List<String> {
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
        val c = line[i]
        when {
            c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                current.append('"'); i++
            }
            c == '"' -> inQuotes = !inQuotes
            c == ',' && !inQuotes -> {
                fields.add(current.toString()); current.clear()
            }
            else -> current.append(c)
        }
        i++
    }
    fields.add(current.toString())
    return fields.map { it.trim() }
}

fun parseItems(lines: List<String>): List<Book> {
    if (lines.isEmpty()) return emptyList()
    val header = parseCsvLine(lines.first()).map { it.lowercase() }
    return lines.drop(1)
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val row = parseCsvLine(line)
            fun col(name: String) = header.indexOf(name).takeIf { it >= 0 }?.let { row.getOrNull(it) }
            val title = col("title")?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null

            Book(
                title = title,
                author = col("author").orEmpty(),
                genre = col("genre").orEmpty(),
                length = col("length")?.toIntOrNull(),
                description = col("description").orEmpty(),
                cover = ""
            )
        }
}

@Composable
fun ImportDataScreen() {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()

    var parsed by remember { mutableStateOf<List<Book>>(emptyList()) }
    var skipped by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }


    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {
            busy = true
            status = resources.getString(R.string.reading_file)
            try {
                val lines = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)!!
                        .bufferedReader()
                        .use { it.readLines() }
                }
                val items = parseItems(lines)
                parsed = items
                skipped = lines.drop(1).count { it.isNotBlank() } - items.size
                status = null
            } catch (e: Exception) {
                parsed = emptyList()
                status = resources.getString(R.string.read_file_failed, e.message)
            } finally {
                busy = false
            }
        }
    }

    ImportDataChild(
        books = parsed,
        skippedCount = skipped,
        status = status,
        busy = busy,
        onChooseFile = { picker.launch(arrayOf("*/*")) },
        onCancel = { parsed = emptyList(); skipped = 0 },
        onUpload = {
            scope.launch {
                busy = true
                status = resources.getString(R.string.uploading)
                try {
                    parsed.forEach { BookRepository.addToTbr(it) }   // your function
                    status = resources.getQuantityString(R.plurals.books_uploaded, parsed.size, parsed.size)
                    parsed = emptyList()
                    skipped = 0
                } catch (e: Exception) {
                    status = resources.getString(R.string.upload_failed, e.message)
                } finally {
                    busy = false
                }
            }
        }
    )
}

@Composable
fun ImportDataChild(
    books: List<Book>,
    skippedCount: Int,
    status: String?,
    busy: Boolean,
    onChooseFile: () -> Unit,
    onCancel: () -> Unit,
    onUpload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(enabled = !busy, onClick = onChooseFile, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.choose_csv_file), fontSize = 30.sp)
        }

        status?.let {
            Spacer(Modifier.height(8.dp))
            Text(it)
        }

        if (books.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                pluralStringResource(R.plurals.books_ready, books.size, books.size) + if (skippedCount > 0) " " + pluralStringResource(R.plurals.rows_skipped, skippedCount, skippedCount) else ""
            )

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(books) { book ->
                    BookCard(book)
                    HorizontalDivider()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = onCancel
                ) { Text(stringResource(R.string.cancel), fontSize = 25.sp) }

                Button(
                    enabled = !busy,
                    onClick = onUpload
                ) { Text(stringResource(R.string.upload_count, books.size), fontSize = 25.sp) }
            }
        }
    }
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
}

//Scan barcode
@Composable
fun BarcodeScreen(
    onChangeInput: (String) -> Unit
){
    val context = LocalContext.current
    val resources = LocalResources.current
    var isbn by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }


    fun changeISBN(){ isbn = null}
    val current = isbn
    if (current == null) {
        BarcodeChild(
            message = message,
            onScanClick = {
                message = null
                launchScanner(
                    context = context,
                    onIsbn = { isbn = it },
                    onNotIsbn = { message = resources.getString(R.string.not_a_book_barcode)},
                    onError = { message = resources.getString(R.string.scan_failed) }
                )
            }
        )
    } else {
        ISBNUseScreen(
            isbn = current,
            ::changeISBN,
            onChangeInput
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
        Button(onClick = onScanClick) { Text(stringResource(R.string.scan_a_book), fontSize = 30.sp) }
        if (message != null) {
            Spacer(Modifier.height(16.dp))
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}

sealed interface LookupState {
    data object Loading : LookupState
    data class Found(val output: Book) : LookupState
    data object NotFound : LookupState
    data object Error : LookupState
}

@Composable
fun ISBNUseScreen(
    isbn: String,
    changeISBN: () -> Unit,
    onChangeBeforeScan: (String) -> Unit
) {
    var state by remember(isbn) { mutableStateOf<LookupState>(LookupState.Loading) }
    val bookManager = remember { BookManager() }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var output = Book("","","",0,"","")
    LaunchedEffect(isbn) {
        state = LookupState.Loading
        state = try {
            bookManager.retrieveISBN(isbn)
                .let { LookupState.Found(it) }
                ?: LookupState.NotFound
        } catch (e: CancellationException) {
            throw e   // don't swallow cancellation
        } catch (e: Exception) {
            LookupState.Error
        }
    }
    fun changeOutput(x: Book){
        output = x
    }
    fun onScanAgainNoChange(){
        scope.launch {
            runCatching { BookRepository.addToTbr(output) }
                .onSuccess { error = null }
                .onFailure { error = it.message }
        }
        changeISBN()

    }

    ISBNUseChild(
        isbn = isbn,
        state = state,
        onScanAgain = ::onScanAgainNoChange,
        onChangeBeforeScan = { onChangeBeforeScan(isbn) },
        ::changeOutput
    )
}

@Composable
fun ISBNUseChild(
    isbn: String,
    state: LookupState,
    onScanAgain: () -> Unit,
    onChangeBeforeScan: () -> Unit,
    changeOutput: (Book) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (state) {
            LookupState.Loading -> CircularProgressIndicator()
            is LookupState.Found -> {
                changeOutput(state.output)
                BookCard(state.output)
            }
            LookupState.NotFound -> Text(stringResource(R.string.no_book_found, isbn))
            LookupState.Error -> Text(stringResource(R.string.lookup_failed))
        }
        Text(isbn)

        Spacer(Modifier.height(24.dp))
        Button(onClick = onScanAgain) { Text(stringResource(R.string.add_to_tbr_and_scan_another), fontSize = 20.sp) }
        Button(onClick = onChangeBeforeScan) { Text(stringResource(R.string.modify_book_info), fontSize = 25.sp) }
    }
}

@Composable
fun ChangeAPIOutputScreen(isbn: String?,moveToScan: ()-> Unit){
    var state by remember(isbn) { mutableStateOf<LookupState>(LookupState.Loading) }
    val bookManager = remember { BookManager() }
    var output by remember { mutableStateOf(Book("","","",0,"","")) }
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf(BookInput()) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(isbn) {
        state = LookupState.Loading
        state = try {
            val book = bookManager.retrieveISBN(isbn)
            input = book.toInput()
            LookupState.Found(book)
        } catch (e: CancellationException) {
            throw e   // don't swallow cancellation
        } catch (e: Exception) {
            LookupState.Error
        }
    }


    ChangeAPIOutputChild(
        isbn,
        state,
        input = input,
        onInputChange = { input = it },
        error = error,
        onSubmit = {
            scope.launch {
                runCatching { BookRepository.addToTbr(input.toBook()) }
                    .onSuccess { moveToScan() }
                    .onFailure { error = it.message }
            }
        }
    )
}

@Composable
fun ChangeAPIOutputChild(
    isbn: String?,
    state: LookupState,
    input: BookInput,
    onInputChange: (BookInput) -> Unit,
    error: String?,
    onSubmit: () -> Unit
){
    when (state) {
        LookupState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        LookupState.NotFound -> Text(stringResource(R.string.no_book_found, isbn.orEmpty()), Modifier.padding(16.dp))
        LookupState.Error -> Text(stringResource(R.string.lookup_failed), Modifier.padding(16.dp))
        is LookupState.Found -> {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.check_details_before_adding), style = MaterialTheme.typography.titleMedium)
                BookFields(input, onInputChange)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = onSubmit,
                    enabled = input.isValid,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.add_to_tbr), fontSize = 25.sp) }
            }
        }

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
                    .fillMaxHeight()
                    .fillMaxWidth()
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
                    .fillMaxHeight()
                    .fillMaxWidth()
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
    input.title?.let {
        OutlinedTextField(
            it, { onInputChange(input.copy(title = it)) },
            label = { Text(stringResource(R.string.field_title)) }, modifier = fill
        )
    }
    input.author?.let {
        OutlinedTextField(
            it, { onInputChange(input.copy(author = it)) },
            label = { Text(stringResource(R.string.field_author)) }, modifier = fill
        )
    }
    OutlinedTextField(
        input.genre, { onInputChange(input.copy(genre = it)) },
        label = { Text(stringResource(R.string.field_genre)) }, modifier = fill
    )
    OutlinedTextField(
        input.length, { onInputChange(input.copy(length = it.filter(Char::isDigit))) },
        label = { Text(stringResource(R.string.field_length_pages)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = fill
    )
    OutlinedTextField(
        input.description, { onInputChange(input.copy(description = it)) },
        label = { Text(stringResource(R.string.field_description)) }, modifier = fill
    )
    OutlinedTextField(
        input.cover, { onInputChange(input.copy(cover = it)) },
        label = { Text(stringResource(R.string.field_cover_url)) }, modifier = fill
    )
}