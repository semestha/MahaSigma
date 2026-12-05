package com.semesthaabdufathi.mahasigma.data.repository

import com.semesthaabdufathi.mahasigma.data.remote.MahasiswaApiService
import com.semesthaabdufathi.mahasigma.data.remote.toDomain
import com.semesthaabdufathi.mahasigma.data.remote.toDto
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa
import com.semesthaabdufathi.mahasigma.domain.repository.MahasiswaRepository

class MahasiswaRepositoryImpl(
    private val apiService: MahasiswaApiService
) : MahasiswaRepository {

    override suspend fun getAllMahasiswa(): List<Mahasiswa> {
        return apiService.getAllMahasiswa().map { it.toDomain() }
    }

    override suspend fun getMahasiswaById(id: String): Mahasiswa {
        return apiService.getMahasiswaById(id).toDomain()
    }

    override suspend fun createMahasiswa(mahasiswa: Mahasiswa): Mahasiswa {
        return apiService.createMahasiswa(mahasiswa.toDto()).toDomain()
    }

    override suspend fun updateMahasiswa(id: String, mahasiswa: Mahasiswa): Mahasiswa {
        return apiService.updateMahasiswa(id, mahasiswa.toDto()).toDomain()
    }

    override suspend fun deleteMahasiswa(id: String) {
        val response = apiService.deleteMahasiswa(id)
        if (!response.isSuccessful) {
            throw Exception("Gagal menghapus data dari server (Kode: ${response.code()})")
        }
    }
}