package com.example.app_de_filmes

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.app_de_filmes.ui.theme.App_de_FilmesTheme

data class Movie(val id: Int, val title: String, val year: Int, val imageUri: Uri?)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App_de_FilmesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieSearchScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieSearchScreen() {
    val movieList = remember { mutableStateListOf<Movie>() }
    var searchQuery by remember { mutableStateOf("") }

    val filteredMovies by remember(searchQuery) {
        derivedStateOf {
            movieList.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }

    // Campos para novo filme
    var newTitle by remember { mutableStateOf("") }
    var newYear by remember { mutableStateOf("") }
    val imageUriState = remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUriState.value = uri
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar filme...") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {})
        )

        // Formulário de novo filme
        Text("Adicionar novo filme", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
        OutlinedTextField(
            value = newYear,
            onValueChange = { newYear = it },
            label = { Text("Ano") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
        )
        Button(onClick = { imagePickerLauncher.launch("image/*") }) {
            Text("Selecionar imagem")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onClick@{
            val yearInt = newYear.toIntOrNull() ?: return@onClick
            val newMovie = Movie(
                id = movieList.size + 1,
                title = newTitle,
                year = yearInt,
                imageUri = imageUriState.value
            )
            movieList.add(newMovie)
            newTitle = ""
            newYear = ""
            imageUriState.value = null
        }) {
            Text("Adicionar Filme")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredMovies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhum filme encontrado.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredMovies.size) { index ->
                    val movie = filteredMovies[index]
                    MovieCard(movie = movie)

                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        Button(onClick = {
                            val updated = movie.copy(title = "${movie.title} (Editado)")
                            val i = movieList.indexOfFirst { it.id == movie.id }
                            if (i != -1) movieList[i] = updated
                        }) {
                            Text("Editar")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(onClick = {
                            movieList.removeAll { it.id == movie.id }
                        }) {
                            Text("Excluir")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovieCard(movie: Movie) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        movie.imageUri?.let { uri ->
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                    )
                )
        )

        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MovieSearchPreview() {
    App_de_FilmesTheme {
        MovieSearchScreen()
    }
}
