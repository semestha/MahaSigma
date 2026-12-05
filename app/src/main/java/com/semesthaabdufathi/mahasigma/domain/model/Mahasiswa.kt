package com.semesthaabdufathi.mahasigma.domain.model

data class Mahasiswa(
    val id: String = "",
    val nim: String,
    val nama: String,
    val jurusan: String,
    val angkatan: String,
    val email: String
)