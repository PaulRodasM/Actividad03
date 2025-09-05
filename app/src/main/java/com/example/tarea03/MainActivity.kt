package com.example.tarea03

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tarea03.entities.Pokemon
import com.example.tarea03.service.ApiService
import com.example.tarea03.ui.theme.Tarea03Theme
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(ApiService::class.java)

        setContent {
            Tarea03Theme {
                var pokemons by remember { mutableStateOf<List<Pokemon>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    api.getPokemons().enqueue(object : Callback<Map<String, Any>> {
                        override fun onResponse(
                            call: Call<Map<String, Any>>,
                            response: Response<Map<String, Any>>
                        ) {
                            if (response.isSuccessful) {
                                val body = response.body()
                                val results = body?.get("results") as? List<Map<String, String>>
                                pokemons = results?.map {
                                    Pokemon(it["name"] ?: "", it["url"] ?: "")
                                } ?: emptyList()
                                println("✅ Recibidos ${pokemons.size} pokemones")
                            } else {
                                println("❌ Error en la API: ${response.code()}")
                            }
                            isLoading = false
                        }

                        override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                            println("❌ Falló la API: ${t.message}")
                            isLoading = false
                        }
                    })
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isLoading -> CircularProgressIndicator()
                            pokemons.isEmpty() -> Text("No se recibieron pokemones")
                            else -> LazyColumn(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                items(pokemons) { pokemon ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = pokemon.name.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = pokemon.url,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
