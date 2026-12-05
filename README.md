<div align="center">
  <img src="docs/logo.png" alt="Logo MahaSigma" width="120" />
  <h1>MahaSigma</h1>
  <p><strong>Sistem Informasi Mahasiswa Berbasis Android & REST API</strong></p>
</div>

---

## Deskripsi Proyek
**MahaSigma** adalah aplikasi mobile Android berbasis **Kotlin** dan **XML (Material 3)** yang dirancang untuk mengelola data akademik mahasiswa secara *real-time* melalui integrasi REST API dari **MockAPI.io**. Proyek ini dibuat untuk memenuhi tugas Ujian Tengah Semester (UTS) Praktikum Pemrograman Mobile.

## Identitas Pengembang
* **Nama:** Semestha Abdu Fathi
* **NIM:** 251110010
* **Kelas / Mata Kuliah:** Pemrograman Mobile 2
* **Dosen Pengampu:** Ilham Akhsani M.kom

---

## Fitur Utama
1. **Operasi CRUD Lengkap (REST API):**
    * **Tampil Daftar (`GET`):** Menampilkan seluruh data mahasiswa beserta ringkasan statistik akademik.
    * **Detail Mahasiswa (`GET by ID`):** Memuat data terbaru mahasiswa dari server berdasarkan ID saat kartu dipilih.
    * **Tambah Data (`POST`):** Menambahkan data mahasiswa baru (NIM, Nama, Jurusan, Angkatan, Email).
    * **Perbarui Data (`PUT`):** Mengubah informasi mahasiswa yang sudah tersimpan.
    * **Hapus Data (`DELETE`):** Menghapus data mahasiswa dilengkapi dialog konfirmasi keamanan (`MaterialAlertDialog`).
2. **Validasi Input Terpusat:** Pemeriksaan kolom wajib isi, NIM angka minimal 9 digit, Nama dan Jurusan tanpa angka, Angkatan khusus angka, serta validasi format Email sebelum dikirim ke server.
3. **Pencarian & Filter Interaktif:** Pencarian lokal *real-time* berdasarkan **Nama** atau **NIM**, serta filter interaktif berdasarkan **Tahun Angkatan** dan **Program Studi**.
4. **Manajemen UI State & Pull-to-Refresh:** Penanganan visual untuk status *Loading* (*Shimmer* kustom), *Success*, *Empty*, dan *Error* dengan tombol *Coba Lagi*, serta pembaruan data lewat `SwipeRefreshLayout`.
5. **Desain Modern Flat UI & Bento Grid:** Menggunakan komponen kustom (`NotchedCardDrawable`, `ShimmerView`, `SplashIllustrationView`), animasi *Splash Screen* otomatis, dan tata letak *edge-to-edge*.

---

## Arsitektur & Teknologi
Proyek ini menerapkan pola **Clean Architecture** yang memisahkan logika bisnis, komunikasi jaringan, dan antarmuka pengguna:

```text
com.semesthaabdufathi.mahasigma
├── domain/          # Model inti (Mahasiswa), kontrak Repository, dan validasi bisnis (MahasiswaUseCases)
├── data/            # Retrofit API Service, DTO & Mapper JSON, serta implementasi Repository
├── di/              # Manual Dependency Injection (AppContainer & MahaSigmaApp)
└── presentation/    # ViewModel + StateFlow, UI States, Adapter, Custom Views, dan Activities
```

* **Bahasa & UI:** Kotlin, Android XML, ViewBinding, Material Components (Material 3), ConstraintLayout, RecyclerView, SwipeRefreshLayout
* **Networking & Async:** Retrofit 2, Gson Converter, Kotlin Coroutines, `StateFlow`
* **Backend API:** MockAPI.io (`resource: mahasiswa`)

---

## Cara Menjalankan Proyek
1. *Clone* repositori ini ke komputer lokal:
   ```bash
   git clone [https://github.com/username-kamu/MahaSigma.git](https://github.com/username-kamu/MahaSigma.git)
   ```
2. Buka folder proyek menggunakan **Android Studio**.
3. Tunggu proses **Gradle Sync** selesai dan pastikan perangkat terhubung ke internet.
4. Jalankan aplikasi pada emulator Android atau perangkat fisik melalui tombol **Run (`▶`)**.