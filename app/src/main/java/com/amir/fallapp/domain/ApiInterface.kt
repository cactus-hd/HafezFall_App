package com.amir.fallapp.domain

import com.amir.fallapp.model.FallList
import retrofit2.http.GET

interface ApiInterface {

    @GET("/apis-1/hafez-tabir")
    suspend fun getFall(): retrofit2.Response<FallList>

}