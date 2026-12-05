package com.semesthaabdufathi.mahasigma.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.semesthaabdufathi.mahasigma.data.remote.MahasiswaApiService
import com.semesthaabdufathi.mahasigma.data.repository.MahasiswaRepositoryImpl
import com.semesthaabdufathi.mahasigma.domain.repository.MahasiswaRepository
import com.semesthaabdufathi.mahasigma.domain.usecase.MahasiswaUseCases
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.MahasiswaViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer {

    companion object {
        private const val BASE_URL = "https://6b123063346a7b14ea74b772.mockapi.io/"
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val apiService: MahasiswaApiService by lazy {
        retrofit.create(MahasiswaApiService::class.java)
    }

    val mahasiswaRepository: MahasiswaRepository by lazy {
        MahasiswaRepositoryImpl(apiService)
    }

    val mahasiswaUseCases: MahasiswaUseCases by lazy {
        MahasiswaUseCases(mahasiswaRepository)
    }

    fun provideViewModelFactory(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MahasiswaViewModel::class.java)) {
                    return MahasiswaViewModel(mahasiswaUseCases) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}