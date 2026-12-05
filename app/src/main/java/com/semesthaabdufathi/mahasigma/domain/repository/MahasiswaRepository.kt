package com.semesthaabdufathi.mahasigma.domain.repository

import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa

interface MahasiswaRepository {
    suspend fun getAllMahasiswa(): List<Mahasiswa>
    suspend fun getMahasiswaById(id: String): Mahasiswa
    suspend fun createMahasiswa(mahasiswa: Mahasiswa): Mahasiswa
    suspend fun updateMahasiswa(id: String, mahasiswa: Mahasiswa): Mahasiswa
    suspend fun deleteMahasiswa(id: String)
}