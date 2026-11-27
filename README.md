# TugasKu — Agenda Tugas Kuliah

UTS Take-Home Pemrograman Bergerak (3 SKS) — Universitas Al Azhar Indonesia

| | |
|---|---|
| Nama | Zikrul Naufal Aqil |
| NIM | 0112523044 |
| Topik | B — Agenda Tugas Kuliah (digit NIM terakhir: 4) |
| Link video | `<isi link video>` |

## Deskripsi
TugasKu adalah aplikasi Android sederhana untuk mencatat tugas kuliah. Pengguna dapat menambah tugas
(nama, mata kuliah, catatan), melihat detailnya, mengubah, menghapus, dan menandai tugas
Selesai / Belum selesai. Data disimpan secara lokal sehingga tidak hilang saat aplikasi ditutup.

## Teknologi
- Kotlin, Android Studio, Jetpack Compose, Material 3
- Navigation Compose 2.9.5
- ViewModel + StateFlow (Lifecycle 2.11.0)
- Room 2.8.4 (KSP 2.3.6)
- Preferences DataStore 1.1.7
- AGP 9.4.1, Kotlin 2.2.10, compileSdk 37, minSdk 24

## Fitur
1. **Daftar Tugas** — LazyColumn, ringkasan jumlah selesai, pesan saat daftar kosong, checkbox ubah status.
2. **Detail Tugas** — info lengkap, tombol Tandai Selesai/Belum Selesai, Edit, dan Hapus (dengan konfirmasi).
3. **Form Tambah/Ubah** — satu layar untuk Create dan Update; validasi *Nama tugas tidak boleh kosong*.
4. **Room Database** — data tetap ada setelah aplikasi ditutup/dibuka.
5. **Mode tampilan ringkas** — ikon ⚙ di layar Daftar; disimpan dengan DataStore dan tetap aktif setelah restart.

## Arsitektur
```
Compose UI  →  ViewModel (StateFlow UiState)  →  Repository  →  Room (DAO / Database)
                         ↘  UserPreferences  →  Preferences DataStore
```

## Struktur file
| File | Peran |
|---|---|
| `TugasKuApplication.kt` | Membuat Database, Repository, DataStore satu kali |
| `data/local/Task.kt` | Entity Room + label status (`statusLabel`) |
| `data/local/TaskDao.kt` | Query CRUD dan ubah status |
| `data/local/TaskDatabase.kt` | Database Room (singleton) |
| `data/repository/TaskRepository.kt` | Perantara ViewModel ↔ DAO |
| `data/preferences/UserPreferences.kt` | DataStore Mode Ringkas |
| `ui/viewmodel/TaskListViewModel.kt` | UiState daftar + event status & mode ringkas |
| `ui/viewmodel/TaskDetailViewModel.kt` | UiState detail + event status & hapus |
| `ui/viewmodel/TaskFormViewModel.kt` | UiState form + validasi + simpan |
| `ui/viewmodel/AppViewModelProvider.kt` | Factory pembuat ViewModel |
| `ui/navigation/TugasKuNavHost.kt` | Route & NavHost 3 layar |
| `ui/screen/*.kt` | Tiga layar Compose |
| `ui/components/StatusChip.kt` | Label status |

## Cara menjalankan
1. Buka folder project di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Pilih emulator/HP (Android 7.0 / API 24 ke atas), tekan **Run**.
   Atau dari terminal: `.\gradlew.bat assembleDebug`

## Data demonstrasi (diinput manual saat demo)
| Nama Tugas | Mata Kuliah | Catatan | Status |
|---|---|---|---|
| Simulasi Hello World | Mobile Programming | Download Android Studio dan jalankan hello world lalu submit | Belum selesai |
| PERHITUNGAN GRAYSCALE | JST/ANN | Demo program Jupyter Notebook untuk menghitung progres perhitungan grayscale | Belum selesai |
| Simulasi Cuda | Komputasi Paralel | Membuat simulasi CUDA pada Jupyter Notebook, bisa memakai Google Colab | Belum selesai |
| KUIS | MANAJEMEN PPL | Kuis di e-learning | Belum selesai |
| TUGAS AUTOMATA | TBA | Jelaskan definisi regular grammar beserta contoh dan diagramnya | Belum selesai |

## Deklarasi Penggunaan AI
- **Alat:** Claude (Anthropic), model Claude Opus 5.5, melalui aplikasi Claude dengan akses ke folder project.
- **Tujuan:** audit konfigurasi project, pemilihan versi dependency, dan implementasi kode aplikasi.
- **Bagian yang dibantu:** konfigurasi Gradle (`libs.versions.toml`, `build.gradle.kts`), `AndroidManifest.xml`,
  dan seluruh file Kotlin di `data/`, `ui/viewmodel/`, `ui/navigation/`, `ui/screen/`, `ui/components/`,
  `TugasKuApplication.kt`, `MainActivity.kt`, serta draf README ini. Kode tersebut ditulis oleh AI.
- **Peran mahasiswa:** membuat project awal di Android Studio, menjalankan Gradle Sync dan build, mengatasi kendala emulator (beralih ke emulator Pixel 10a), menguji seluruh fitur di emulator, menginput lima data demonstrasi, mengelola commit Git, mempelajari kode untuk verifikasi, serta merekam dan menarasikan video penjelasan.
