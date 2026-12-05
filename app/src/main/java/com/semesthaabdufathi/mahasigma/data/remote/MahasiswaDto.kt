package com.semesthaabdufathi.mahasigma.data.remote

import com.google.gson.annotations.SerializedName
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa

data class MahasiswaDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("jurusan")
    val jurusan: String,

    @SerializedName("angkatan")
    val angkatan: String,

    @SerializedName("email")
    val email: String
)

fun MahasiswaDto.toDomain(): Mahasiswa {
    return Mahasiswa(
        id = id.orEmpty(),
        nim = nim,
        nama = nama,
        jurusan = jurusan,
        angkatan = angkatan,
        email = email
    )
}

fun Mahasiswa.toDto(): MahasiswaDto {
    return MahasiswaDto(
        id = id.ifBlank { null },
        nim = nim,
        nama = nama,
        jurusan = jurusan,
        angkatan = angkatan,
        email = email
    )
}