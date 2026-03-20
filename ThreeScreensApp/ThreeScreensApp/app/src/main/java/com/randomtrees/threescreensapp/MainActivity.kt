package com.randomtrees.threescreensapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.core.net.toFile
import com.chaquo.python.Python
import com.chaquo.python.PyObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import org.json.JSONObject
import com.randomtrees.threescreensapp.ui.theme.ThreeScreensAppTheme
import org.json.JSONException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class DocumentType {
    PASSPORT,
    INVOICE
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThreeScreensAppTheme {
                                                                                                    // Sets the theme and the initial content view.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()                                                                    // The root screen containing navigation.
                }
            }
        }
    }
}

class MainViewModel : ViewModel() {
                                                                                                    // Manages JSON data for the application.
    private val _jsonData = MutableStateFlow(JSONObject())
    val jsonData = _jsonData.asStateFlow()

    fun updateJsonData(newJsonData: JSONObject) {
                                                                                                    // Updates JSON data state.
        _jsonData.value = newJsonData
    }
}

@Composable
fun MainScreen() {
                                                                                                    // Composable for main navigation logic.
    val navController = rememberNavController()
    val JSONViewModel: MainViewModel = viewModel()
//    val docViewModel: MainViewModel = viewModel()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("namePlate") { NamePlateExtractionScreen(navController, JSONViewModel) }
        composable("documentExtraction") { DocumentExtractionScreen(navController, JSONViewModel) }
        composable("jsonPreview") { JsonPreviewScreen(navController, JSONViewModel) }
    }
}

@Composable
fun HomeScreen(navController: NavHostController) {
                                                                                                    // Home screen with buttons to navigate to other screens.
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = { navController.navigate("namePlate") }) {
                Text("Go to NamePlate Extraction")
            }
            Button(onClick = { navController.navigate("documentExtraction") }) {
                Text("Go to Document Extraction")
            }
        }
    }
}

@Composable
fun DocumentExtractionScreen(navController: NavHostController, viewModel: MainViewModel) {
                                                                                                    // Document Extraction Use Case Screen
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedDocumentType by remember { mutableStateOf<String?>(null) }
    var isDropdownExpanded by remember { mutableStateOf(false) }                              // To track if the dropdown is open
    val context = LocalContext.current
    val documentTypes = listOf("Passport", "Tax Invoice")                                           // List of document types
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = {
            selectedImageUri = it
        }
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                                                                                                    // Display the image only if the URI is not null
            selectedImageUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Selected document image",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
            } ?: Spacer(modifier = Modifier.weight(1f))

                                                                                                    // Conditionally display the button rows
            if (selectedImageUri == null || selectedDocumentType == null) {
                                                                                                    // Buttons for "Camera" and "Local Images"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Text("Camera")
                    }
                    Button(onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Text("Local Images")
                    }
                }
            }

                                                                                                    // Dropdown for selecting document type if no document type has been selected
            if (selectedDocumentType == null && selectedImageUri != null) {
                Button(onClick = { isDropdownExpanded = true }) {
                    Text(text = "Select Document Type: ${selectedDocumentType ?: "None"}")
                }
                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                        DropdownMenuItem(text = { Text("Passport") }, onClick = {
                            selectedDocumentType = "Passport"
                            isDropdownExpanded = false
                        }
                        )
                        DropdownMenuItem(text = { Text("Tax Invoice") }, onClick = {
                            selectedDocumentType = "Tax Invoice"
                            isDropdownExpanded = false
                        })
                    }
                }
            }

                                                                                                    // Buttons for "Extract Information" and "Results" if both image and document type are selected
            if (selectedImageUri != null && selectedDocumentType != null) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { invokePythonScript(context, selectedImageUri, viewModel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text("Extract Information")
                    }
                    Button(
                        onClick = { navController.navigate("jsonPreview") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text("Results")
                    }
                }
            }
        }
    }



@Composable
fun NamePlateExtractionScreen(navController: NavHostController, viewModel: MainViewModel) {
                                                                                                    // Name Plate Use Case Screen
    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = {
            selectedImageUri = it
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
                                                                                                    // Display the image only if the URI is not null
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),                                                            // This makes the image expand to fill available space
                    contentScale = ContentScale.Crop
                )
                Button(
                    onClick = { invokePythonScript(context, selectedImageUri, viewModel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text("Extract Information")
                }
                Button(
                    onClick = { navController.navigate("jsonPreview") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text("Results")
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))                                              // This spacer will take up all available space if there is no image
                                                                                                    // Display original three-button row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),                                                             // Padding for aesthetic spacing
                    horizontalArrangement = Arrangement.SpaceEvenly                                 // Distribute buttons evenly
                ) {
                    Button(onClick = { /* TODO: Implement camera functionality */ }) {
                        Text("Camera")
                    }

                    Button(onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Text("Local Images")
                    }

                    Button(onClick = { navController.navigate("jsonPreview") }) {
                        Text("Results")
                    }
                }
            }
        }
    }
}

fun uriToBase64(context: Context, uri: Uri): String {
                                                                                                    // Function to convert user-picked image to base64 to send to inference script.
    val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
    val bitmap = BitmapFactory.decodeStream(inputStream)
    val byteArrayOutputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
    val byteArray = byteArrayOutputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.NO_WRAP)
}

fun invokePythonScript(context: Context, imageUri: Uri?, viewModel: MainViewModel) {
                                                                                                    // Function that sends Kotlin data to Python script to perform data extraction.
    imageUri?.let { uri ->
        val base64ImageJson = uriToBase64(context, uri)
        val py = Python.getInstance()
        val pyobj = py.getModule("Inference")
        val prompt = "Extract all relevant data field labels and values."
        val documentType = "nameplate"

        val result: PyObject = pyobj.callAttr("performInference", base64ImageJson, prompt, documentType)
        val resultString = result.toString()
        try {
            val jsonObject = JSONObject(resultString)
            viewModel.updateJsonData(jsonObject)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}

@Composable
fun JsonPreviewScreen(navController: NavHostController,  viewModel: MainViewModel) {
    val jsonData by viewModel.jsonData.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.weight(1f)) {
            val keys = jsonData.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = jsonData.getString(key)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = key, style = MaterialTheme.typography.bodyMedium)
                        Text(text = value, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Button(
            onClick = { navController.navigate("home") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Text("Go Back to Home")
        }
    }
}
