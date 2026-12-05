package com.semesthaabdufathi.mahasigma.domain.usecase

import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa
import com.semesthaabdufathi.mahasigma.domain.repository.MahasiswaRepository

class MahasiswaUseCases(private val repository: MahasiswaRepository) {

    suspend fun getAllMahasiswa(): List<Mahasiswa> {
        return repository.getAllMahasiswa()
    }

    suspend fun getMahasiswaById(id: String): Mahasiswa {
        if (id.isBlank()) {
            throw IllegalArgumentException("ID mahasiswa tidak valid.")
        }
        return repository.getMahasiswaById(id)
    }

    suspend fun createMahasiswa(mahasiswa: Mahasiswa): Mahasiswa {
        val dataBersih = bersihkanDanValidasi(mahasiswa)
        return repository.createMahasiswa(dataBersih)
    }

    suspend fun updateMahasiswa(id: String, mahasiswa: Mahasiswa): Mahasiswa {
        if (id.isBlank()) {
            throw IllegalArgumentException("ID mahasiswa tidak ditemukan untuk diperbarui.")
        }
        val dataBersih = bersihkanDanValidasi(mahasiswa)
        return repository.updateMahasiswa(id, dataBersih)
    }

    suspend fun deleteMahasiswa(id: String) {
        if (id.isBlank()) {
            throw IllegalArgumentException("ID mahasiswa tidak ditemukan untuk dihapus.")
        }
        repository.deleteMahasiswa(id)
    }

    private fun bersihkanDanValidasi(mhs: Mahasiswa): Mahasiswa {
        val nim = mhs.nim.trim()
        val nama = mhs.nama.trim()
        val jurusan = mhs.jurusan.trim()
        val angkatan = mhs.angkatan.trim()
        val email = mhs.email.trim()

        // 1. Cek kolom kosong
        if (nim.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || angkatan.isEmpty() || email.isEmpty()) {
            throw IllegalArgumentException("Semua kolom wajib diisi dan tidak boleh kosong!")
        }

        // 2. Validasi NIM: hanya angka dan minimal 9 digit
        if (!nim.all { it.isDigit() }) {
            throw IllegalArgumentException("NIM hanya boleh berisi angka!")
        }
        if (nim.length < 9) {
            throw IllegalArgumentException("NIM minimal harus terdiri dari 9 angka!")
        }

        // 3. Validasi Nama: tidak boleh mengandung angka
        if (nama.any { it.isDigit() }) {
            throw IllegalArgumentException("Nama tidak boleh mengandung angka!")
        }

        // 4. Validasi Jurusan: tidak boleh mengandung angka
        if (jurusan.any { it.isDigit() }) {
            throw IllegalArgumentException("Jurusan tidak boleh mengandung angka!")
        }

        // 5. Validasi Angkatan: hanya boleh berisi angka
        if (!angkatan.all { it.isDigit() }) {
            throw IllegalArgumentException("Angkatan hanya boleh berisi angka!")
        }

        // 6. Validasi format Email
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (!emailRegex.matches(email)) {
            throw IllegalArgumentException("Format email tidak valid! (Contoh: nama@kampus.ac.id)")
        }

        return mhs.copy(
            nim = nim,
            nama = nama,
            jurusan = jurusan,
            angkatan = angkatan,
            email = email
        )
    }
}