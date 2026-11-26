package com.example.baismcw3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.baismcw3.ui.theme.BaismCw3Theme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaismCw3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    CharactersScreen(Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun CharactersScreen(modifier: Modifier = Modifier) {
    val api = remember { RickAndMortyApi() }
    val scope = rememberCoroutineScope()
    var idInput by rememberSaveable { mutableStateOf("1") }
    var characters by remember { mutableStateOf(emptyList<Character>()) }
    var selected by remember { mutableStateOf<Character?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }

    fun fetch(single: Boolean) {
        val id = idInput.toIntOrNull()
        if (single && (id == null || id <= 0)) {
            error = "Wpisz poprawne ID: liczbę całkowitą większą od zera."
            return
        }
        scope.launch {
            loading = true
            error = null
            selected = null
            characters = emptyList()
            loaded = false
            try {
                if (single) selected = api.getCharacter(requireNotNull(id))
                else characters = api.getAllCharacters()
                loaded = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: IOException) {
                error = "Nie udało się pobrać danych. Sprawdź połączenie z internetem. ${exception.localizedMessage.orEmpty()}"
            } catch (_: Exception) {
                error = "Nie udało się odczytać odpowiedzi serwera. Spróbuj ponownie."
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Rick & Morty", style = MaterialTheme.typography.headlineMedium)
        Text("Katalog postaci", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { fetch(false) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Pobierz wszystkie postaci")
        }
        OutlinedTextField(
            value = idInput,
            onValueChange = { idInput = it },
            label = { Text("ID postaci") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { fetch(true) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Pobierz postać po ID")
        }
        if (loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text("Pobieranie danych…")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!loading && error == null && !loaded) {
            Text("Wybierz pobranie całej listy albo wpisz ID konkretnej postaci.")
        }
        if (loaded) {
            Text(if (selected != null) "Szczegóły postaci" else "Postaci: ${characters.size}")
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            selected?.let { character ->
                item(key = character.id) { CharacterCard(character) }
            }
            items(characters, key = { it.id }) { CharacterCard(it) }
        }
    }
}

@Composable
private fun CharacterCard(character: Character) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("#${character.id} · ${character.name}", style = MaterialTheme.typography.titleMedium)
            Text("Status: ${character.status} | Gatunek: ${character.species}")
            Text("Płeć: ${character.gender}")
            Text("Pochodzenie: ${character.origin}")
            Text("Lokalizacja: ${character.location}")
            Text("Liczba odcinków: ${character.episodeCount}")
        }
    }
}
