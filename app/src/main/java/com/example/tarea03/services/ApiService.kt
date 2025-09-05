package com.example.tarea03.service

import com.example.tarea03.entities.Pokemon
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("pokemon?limit=20")
    fun getPokemons(): Call<Map<String, Any>>

}
