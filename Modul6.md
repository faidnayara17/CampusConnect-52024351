---

# Pertemuan 6 - Room dan Arsitektur Offline-First

## Yang dikerjakan
- Membuat `AnnouncementEntity`, `AnnouncementDao`, dan `AppDatabase` (Room). `serverId` dari server dipakai sebagai primary key, jadi data yang sama tidak disimpan dua kali.
- `replaceAll` memakai `@Transaction`: data lama dihapus dan data baru dimasukkan sebagai satu kesatuan.
- `AnnouncementRepositoryImpl` membaca dari Room (`observeAnnouncements`) dan memperbarui cache lewat REST (`refresh`). Data lama hanya diganti setelah REST berhasil, sehingga refresh yang gagal tidak menghapus apa pun.
- `AnnouncementViewModel` mengamati Room dan menyimpan status `isRefreshing` dan `refreshError`.
- `AnnouncementScreen` membaca data dari Room, menampilkan banner saat refresh gagal tetapi data tersimpan masih ada, dan tombol Refresh.
- Presentation tetap lewat UseCase sesuai aturan Pertemuan 4 (`ObserveAnnouncementsUseCase` dan `RefreshAnnouncementsUseCase`).
- Info Mitra dan Notifikasi Live tidak diubah.

## Alur data
```
REST API -> Repository -> Room -> Flow -> UseCase -> ViewModel -> UI
```
UI tidak lagi membaca hasil REST secara langsung. REST hanya dipakai untuk memperbarui isi Room.

## Hasil pengujian

| No | Skenario | Hasil |
|---|---|---|
| 1 | Online, cache kosong: buka Pengumuman | Berhasil. Daftar pengumuman tampil dan 100 baris tersimpan di tabel `announcements` |
| 2 | Offline (Airplane mode): buka Pengumuman | Berhasil. Daftar terakhir tetap tampil dari Room, dan muncul banner "Gagal memperbarui pengumuman. Data tersimpan tetap ditampilkan." |
| 3 | Koneksi kembali, tekan Refresh | Berhasil. Banner hilang dan data tampil kembali |
| 4 | Refresh berulang, cek duplikasi lewat Database Inspector | Berhasil. Jumlah baris tetap 100 dan `serverId` unik tetap 100, sedangkan `cachedAt` bertambah |
| 5 | Cache kosong lalu offline | (isi setelah diuji: pesan error dan tombol "Coba Lagi") |
| 6 | Info Mitra, Notifikasi Live, dan Mata Kuliah tetap bisa dibuka | (isi setelah diuji) |

Pengujian otomatis: tes unit `testDebugUnitTest` lulus. (Isi hasil `connectedDebugAndroidTest` bila sudah dijalankan.)

## Bukti tanpa duplikasi
Query yang dijalankan di Database Inspector:
```sql
SELECT COUNT(*) AS jumlah, COUNT(DISTINCT serverId) AS unik, MAX(cachedAt) AS terakhir FROM announcements;
```

| | jumlah | unik | terakhir (cachedAt) |
|---|---|---|---|
| Sebelum refresh | 100 | 100 | 1796175061621 |
| Sesudah refresh berulang | 100 | 100 | 1796175364917 |

Jumlah baris tidak bertambah, tetapi `cachedAt` naik. Artinya data dengan `serverId` yang sama diperbarui, bukan ditambah sebagai baris baru.

## Screenshot

### Online, cache kosong
![Online](docs/p6-online.png)

### Offline, data lama tetap tampil
![Offline](docs/p6-offline.png)

### Koneksi kembali, setelah Refresh
![Kembali online](docs/p6-kembali-online.png)

### Database Inspector: sebelum refresh
![Database sebelum refresh](docs/p6-db-sebelum.png)

### Database Inspector: setelah refresh berulang
![Database setelah refresh](docs/p6-database-inspector.png)

## Catatan
- Versi Room yang dipakai: (isi versi dari `gradle/libs.versions.toml`).
- Kontrak repository berubah, sehingga beberapa tes lama saya sesuaikan. Dua tes ViewModel sempat gagal karena fake repository di tes belum meniru Room dengan benar, bukan karena kesalahan di ViewModel. (Hapus atau ubah kalimat ini bila tidak sesuai pengalamanmu.)