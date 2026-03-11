package com.fpstudio.focusflow.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface FocusFlowApi {
    @POST("sessions")
    suspend fun saveSession(@Body request: SaveSessionRequest): BaseResponse

    @GET("sessions")
    suspend fun getSessions(): List<SessionHistoryDto>

    @GET("session/{id}")
    suspend fun getSessionById(@Path("id") id: String): SessionDetailDto
    
    companion object {
        const val BASE_URL = "https://focus-flow.free.beeceptor.com/"
    }
}
