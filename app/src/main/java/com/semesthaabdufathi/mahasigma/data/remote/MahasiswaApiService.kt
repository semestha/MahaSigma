package com.semesthaabdufathi.mahasigma.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MahasiswaApiService {

    @GET("mahasiswa")
    suspend fun getAllMahasiswa(): List<MahasiswaDto>

    @GET("mahasiswa/{id}")
    suspend fun getMahasiswaById(@Path("id") id: String): MahasiswaDto

    @POST("mahasiswa")
    suspend fun createMahasiswa(@Body mahasiswa: MahasiswaDto): MahasiswaDto

    @PUT("mahasiswa/{id}")
    suspend fun updateMahasiswa(
        @Path("id") id: String,
        @Body mahasiswa: MahasiswaDto
    ): MahasiswaDto

    @DELETE("mahasiswa/{id}")
    suspend fun deleteMahasiswa(@Path("id") id: String): Response<Unit>
}