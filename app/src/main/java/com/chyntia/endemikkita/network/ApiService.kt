package com.chyntia.endemikkita.network

import com.chyntia.endemikkita.model.Endemik
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {

    @GET("endemik.json")
    fun getEndemik(): Call<List<Endemik>>

}