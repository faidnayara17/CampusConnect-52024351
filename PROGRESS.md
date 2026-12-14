# PROGRESS — CampusConnect

Mata Kuliah: Pemrograman Mobile 2 (23525933) — STMIK Kharisma Makassar
NIM: 52024351

---

## Pertemuan 2 — Kotlin Multiplatform (KMP) & Compose Multiplatform

### Ringkasan
Logika data mata kuliah dipindahkan dari modul `:app` (Android) ke modul baru `:shared`
(KMP) sehingga dapat dipakai lintas platform. Modul `:desktopApp` ditambahkan sebagai
bukti bahwa kode yang sama dikonsumsi oleh target Desktop.

### Struktur modul

```
CampusConnect
├── app/              -> UI Android (Jetpack Compose), bergantung ke :shared
├── shared/           -> Modul KMP (target: Android + Desktop/JVM)
│   └── src/
│       ├── commonMain/   MataKuliah, CourseRepository(+Impl), expect getPlatformName()
│       ├── androidMain/  actual getPlatformName() = "Android"
│       └── desktopMain/  actual getPlatformName() = "Desktop/JVM"
└── desktopApp/       -> Aplikasi Compose Desktop (Main.kt), bergantung ke :shared
```

### Perubahan yang dilakukan
| Langkah | Perubahan |
|---|---|
| 1 | Modul `:shared` dibuat; target Desktop ditambahkan lewat `jvm("desktop")`; target iOS tidak dikonfigurasi |
| 2 | `MataKuliah.kt` dipindah ke `commonMain`; dibuat `CourseRepository` + `CourseRepositoryImpl`; `DummyData.kt` dihapus dari `:app` |
| 3 | `expect fun getPlatformName()` di `commonMain` + `actual` di `androidMain` dan `desktopMain` |
| 4 | `implementation(project(":shared"))` pada `app/build.gradle.kts`; `MainActivity` memakai `CourseRepositoryImpl()` |
| 5 | Modul `:desktopApp` + `Main.kt` (Compose Desktop) |
| 6 | Ditambahkan `MataKuliah(6, "Sistem Operasi", 3, "Dewi Anggraini")` di `CourseRepositoryImpl` saja |

### Catatan teknis (penyesuaian terhadap versi tooling proyek)
Proyek ini memakai **AGP 9.4.1**. Sejak AGP 9, plugin `com.android.library` tidak lagi
kompatibel dengan plugin `kotlin.multiplatform`, sehingga modul `:shared` memakai plugin
`com.android.kotlin.multiplatform.library` dengan blok `kotlin { android { ... } }`
(bukan `androidTarget()`). Versi Kotlin dinaikkan ke 2.2.20 agar selaras dengan
Compose Multiplatform 1.9.0.

### Cara menjalankan
- **Android:** pilih konfigurasi `app` lalu klik ▶ Run.
- **Desktop:** `./gradlew :desktopApp:run`

### Bukti Eksekusi

**Android** (HomeScreen menampilkan 6 mata kuliah dari `:shared`)

![Android](docs/screenshots/android.png)

**Desktop** (jendela "CampusConnect Desktop", `Berjalan di: Desktop/JVM`)

![Desktop](docs/screenshots/desktop.png)

### Verifikasi Konsistensi Data (Langkah 6)
Mata kuliah baru hanya ditambahkan pada `CourseRepositoryImpl.kt` di modul `:shared`.
Tanpa mengubah kode `:app` maupun `:desktopApp`, mata kuliah **Sistem Operasi** muncul di
kedua target. Ini membuktikan `:shared` adalah *single source of truth*.

<img width="1919" height="1034" alt="image" src="https://github.com/user-attachments/assets/d8498d1c-02bd-427c-9172-d6fdb53b510f" />

## Pertemuan 4 — Arsitektur Mobile Modern: MVVM, Clean Architecture, DI (Hilt)

### Ringkasan
CampusConnect direfactor ke MVVM + Clean Architecture dengan Hilt sebagai Dependency Injection.
Perilaku aplikasi tidak berubah: daftar 6 mata kuliah tetap tampil. Mulai pertemuan ini,
layer presentation tidak boleh memanggil Repository langsung, melainkan lewat UseCase.

### Diagram alur

```
┌───────────────────────────────┐
│ PRESENTATION  (:app)          │
│ HomeScreen ──► HomeViewModel  │
└───────────────┬───────────────┘
                │ memanggil
                ▼
┌───────────────────────────────┐
│ DOMAIN  (:app/domain)         │
│ GetCoursesUseCase             │
└───────────────┬───────────────┘
                │ bergantung pada interface
                ▼
┌───────────────────────────────┐
│ DATA  (:shared)               │
│ CourseRepository (interface)  │
│ CourseRepositoryImpl          │
└───────────────────────────────┘

Hilt (di/AppModule) menyuntikkan CourseRepositoryImpl -> GetCoursesUseCase -> HomeViewModel
```

### Struktur paket `:app`

```
com.kharisma.campusconnect
├── CampusConnectApp.kt     -> @HiltAndroidApp
├── MainActivity.kt         -> @AndroidEntryPoint
├── presentation/           -> HomeScreen, HomeViewModel
├── domain/                 -> GetCoursesUseCase
├── di/                     -> AppModule (Hilt)
└── ui/theme/               -> tema Compose
```

### Catatan teknis
Proyek memakai AGP 9.4.1 dan Kotlin 2.2.20, sehingga versi pada modul tidak dipakai.
Dipakai Hilt 2.59.2 (dukungan AGP 9), KSP 2.2.20-2.0.4 (selaras versi Kotlin), dan
androidx.hilt 1.4.0. Dependency `hilt-navigation-compose` ditambahkan karena dibutuhkan
oleh `hiltViewModel()`.

---

## Pertemuan 5 — Integrasi Backend & API: REST, GraphQL, dan WebSocket

### Ringkasan
CampusConnect kini mengambil data dari server melalui tiga pendekatan komunikasi, dan
ketiganya dapat dibuka dari halaman menu utama (Navigation Compose):

| Fitur | Teknologi | Library | Endpoint |
|---|---|---|---|
| Pengumuman Kampus | REST | Retrofit + Gson + OkHttp Logging | `https://jsonplaceholder.typicode.com/posts` |
| Info Mitra | GraphQL | Apollo Kotlin 4 | `https://countries.trevorblades.com/` |
| Notifikasi Live | WebSocket | OkHttp `WebSocketListener` + Kotlin Flow | `wss://ws.postman-echo.com/raw` (server echo) |

### Diagram alur

```
REST        AnnouncementScreen -> AnnouncementViewModel -> AnnouncementRepository -> AnnouncementApi (Retrofit) -> JSONPlaceholder
GraphQL     InfoMitraScreen    -> InfoMitraViewModel    -> InfoMitraRepository    -> ApolloClient            -> Countries API
WebSocket   NotificationScreen -> NotificationViewModel -> NotificationSocketManager (OkHttp WebSocket)      -> Server echo
```

Hilt (`di/NetworkModule`, `di/ApolloModule`, `di/SocketModule`) menyuntikkan semua dependency.
Setiap fitur REST/GraphQL memiliki tiga kondisi UI: **Loading**, **Success**, **Error** (+ tombol *Coba Lagi*).

### Struktur file baru (`:app`)

```
data/
├── remote/            AnnouncementApi, AnnouncementDto
├── repository/        Result, AnnouncementRepository, InfoMitraRepository (+ NegaraMitra)
└── NotificationSocketManager.kt
di/                    NetworkModule, ApolloModule, SocketModule
presentation/          Announcement*, InfoMitra*, Notification* (ViewModel + Screen), MenuScreen, AppNavigation
graphql/               GetCountries.graphql, schema.graphqls
```
Model domain `Pengumuman` ditambahkan di `:shared` (`commonMain`).

### Catatan teknis (penyesuaian terhadap toolchain proyek)
- **Apollo Kotlin 4.4.4**, bukan 3.8.2 seperti di modul. Versi 3.8.2 dirilis jauh sebelum AGP 9 / Gradle 9;
  dukungan AGP 9 baru ada sejak Apollo 4.4.0. Konsekuensi: package `com.apollographql.apollo`
  (tanpa angka 3), plugin id `com.apollographql.apollo`.
- **Penanganan error Apollo 4**: `execute()` tidak lagi melempar exception untuk kegagalan jaringan;
  error ada di `response.exception`. `InfoMitraRepository` memeriksanya agar skenario uji
  "server tidak dapat diakses" benar-benar menampilkan pesan error.
- **Skema GraphQL**: Apollo butuh skema untuk menghasilkan `GetCountriesQuery`. Disediakan
  `schema.graphqls` (subset skema Countries API) agar build tidak bergantung pada jaringan.
- **Server echo WebSocket**: memakai Postman Echo karena server contoh pada modul belum tentu aktif.
  Alamat ada di `NotificationSocketManager.SERVER_URL`.
- **WebSocket**: status koneksi memakai `StateFlow`; callback dilindungi `lock` dan hanya
  diproses bila berasal dari socket yang aktif (mencegah status salah saat Putuskan lalu Hubungkan cepat).
- **Navigation Compose 2.9.8** ditambahkan (tidak disebut di Langkah 1 modul, tetapi diperlukan Langkah 13).
- **R8**: aturan keep untuk DTO ditambahkan di `keepRules/rules.keep` karena build release memakai optimasi.

### Perbedaan REST, GraphQL, dan WebSocket pada CampusConnect

| Aspek | REST (Pengumuman) | GraphQL (Info Mitra) | WebSocket (Notifikasi Live) |
|---|---|---|---|
| Pola komunikasi | Request–response | Query–response | Dua arah, koneksi tetap terbuka |
| Siapa yang memulai | Aplikasi | Aplikasi | Aplikasi **dan** server |
| Endpoint | Banyak (`/posts`, `/users`, ...) | Satu endpoint | Satu koneksi `wss://` |
| Bentuk data | Ditentukan server (semua field `Post`) | Ditentukan klien (hanya `name`, `code`, `capital`) | Pesan teks yang dikirim kapan saja |
| Cocok untuk | Data daftar/detail yang diambil sesekali | Data dengan kebutuhan field berbeda tiap layar | Notifikasi/pesan yang harus langsung diterima |
| Tantangan | Over-/under-fetching | Butuh skema & codegen | Siklus hidup koneksi, reconnect, baterai |

Alasan pemilihan: **REST** cukup untuk daftar pengumuman yang diambil saat halaman dibuka;
**GraphQL** menghindari over-fetching karena layar hanya butuh tiga field negara;
**WebSocket** dipakai karena notifikasi harus diterima server-ke-klien tanpa *polling*.

### Skenario pengujian (isi kolom Hasil setelah menjalankan di perangkat/emulator)

| No | Fitur | Skenario | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| 1 | REST | Buka Pengumuman, internet aktif | Daftar pengumuman tampil | ☐ |
| 2 | REST | Buka Pengumuman, koneksi terputus | Pesan error + tombol Coba Lagi | ☐ |
| 3 | REST | Tekan Coba Lagi setelah koneksi pulih | Data berhasil dimuat | ☐ |
| 4 | GraphQL | Buka Info Mitra, internet aktif | Nama, kode, ibu kota tampil | ☐ |
| 5 | GraphQL | Server tidak dapat diakses | Pesan kesalahan tampil | ☐ |
| 6 | WebSocket | Tekan Hubungkan | Status `CONNECTED` | ☐ |
| 7 | WebSocket | Kirim pesan | Pesan diterima kembali & tampil | ☐ |
| 8 | WebSocket | Kirim beberapa pesan | Pesan terbaru paling atas | ☐ |
| 9 | WebSocket | Tekan Putuskan | Status `DISCONNECTED` | ☐ |

### Bukti Eksekusi
Simpan screenshot ke `docs/screenshots/` dengan nama berikut:

| File | Isi |
|---|---|
| `p5-menu.png` | Halaman menu utama |
| `p5-pengumuman-success.png` | Daftar pengumuman |
| `p5-pengumuman-loading.png` | Kondisi loading REST |
| `p5-pengumuman-error.png` | Kondisi error REST + tombol Coba Lagi |
| `p5-info-mitra.png` | Daftar negara (GraphQL) |
| `p5-notifikasi-connected.png` | Status CONNECTED |
| `p5-notifikasi-pesan.png` | Beberapa pesan terkirim/terima, terbaru di atas |
| `p5-notifikasi-disconnected.png` | Status DISCONNECTED setelah Putuskan |

![Menu](docs/screenshots/p5-menu.png)
![Pengumuman](docs/screenshots/p5-pengumuman-success.png)
![Loading](docs/screenshots/p5-pengumuman-loading.png)
![Error](docs/screenshots/p5-pengumuman-error.png)
![Info Mitra](docs/screenshots/p5-info-mitra.png)
![WS Connected](docs/screenshots/p5-notifikasi-connected.png)
![WS Pesan](docs/screenshots/p5-notifikasi-pesan.png)
![WS Disconnected](docs/screenshots/p5-notifikasi-disconnected.png)

### Cara memunculkan kondisi Loading dan Error (untuk screenshot)
- **Error REST**: aktifkan *Airplane mode* (atau matikan Wi-Fi emulator) lalu buka Pengumuman.
- **Loading REST**: buka Pengumuman dan screenshot cepat; atau sementara tambahkan `delay(3000)` di
  awal `muatUlang()` (hapus lagi setelah screenshot).
- **Error GraphQL**: sama seperti Error REST, buka Info Mitra saat offline.
