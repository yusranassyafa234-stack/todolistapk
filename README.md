# To-Do List App (Pemrograman Mobile)

Aplikasi Android berbasis Native (Kotlin & Jetpack Compose) yang dirancang untuk membantu pengguna mencatat, mengelola, dan memantau tugas serta aktivitas harian secara praktis dan terorganisir.

---

## 🎬 Video Demo Tugas 2 (Logika Interaktif & Navigasi)
Tonton video demo alur logika interaktif, validasi input, navigasi layar detail, dan integrasi alarm HP:
👉 **[Tonton Video Demo di Google Drive](https://drive.google.com/file/d/1BMOgXETpYOTlCXAxZvc9mMHHvdwe6BKa/view?usp=drive_link)**

> **Cakupan Video Demo**:
> - **Validasi Input**: Menunjukkan penolakan input tidak valid (judul kosong atau estimasi waktu 0 menit).
> - **Logika Interaktif**: Menghitung estimasi target waktu selesai dan klasifikasi beban kerja (`when`).
> - **Navigasi Antar Layar**: Perpindahan mulus ke `TaskDetailScreen` membawa paket data hasil olahan.
> - **Eksplorasi Intent Implisit**: Menyetel alarm pengingat tugas di aplikasi Jam weker bawaan HP.

---

## 📌 Pengertian Proyek
**To-Do List App** adalah aplikasi manajemen tugas harian yang dibangun menggunakan arsitektur modern Android (Material 3). Aplikasi ini memungkinkan pengguna untuk memantau produktivitas dengan fitur status progres tugas, pembagian kategori, penentuan tingkat prioritas (Tinggi, Sedang, Rendah), serta perencanaan estimasi waktu dan integrasi alarm.

---

## ✨ Fitur-Fitur Utama

### 1. Pengembangan Tugas 3 — Eksplorasi Fitur Perangkat (Pertemuan 12)
- **Layar `DeviceActivity` (Notifikasi, Kamera, Lokasi)**:
  - **Notifikasi Lokal**: Pembuatan `NotificationChannel` (Android 8+), pengecekan & permintaan izin runtime `POST_NOTIFICATIONS` (Android 13+), dan `PendingIntent.FLAG_IMMUTABLE`.
  - **Kamera Bawaan**: Menggunakan `ActivityResultContracts.TakePicturePreview()` untuk mengambil pratinjau foto tanpa izin `CAMERA`, serta menangani pembatalan (`null`) secara aman.
  - **Lokasi Terakhir**: Menggunakan `LocationManager` (`GPS_PROVIDER` + fallback `NETWORK_PROVIDER`) dengan pemeriksaan izin `FINE`/`COARSE_LOCATION`, cek GPS mati, serta menampilkan koordinat lintang, bujur, akurasi, dan waktu.
- **Integrasi Fitur Perangkat ke To-Do List (`TaskDetailScreen`)**:
  - Tombol **Kirim Notifikasi Pengingat Tugas** yang menggabungkan sumber data dinamis To-Do List (`SharedPreferences`) dengan fitur **Notifikasi Lokal**.

### 2. Pemrograman Asinkron dengan Coroutine & API (Pertemuan 11)
- **Daftar Pengguna (`UserListActivity`)**: Mengambil 10 data pengguna dari REST API `JSONPlaceholder` (`https://jsonplaceholder.typicode.com/users`) secara asinkron menggunakan Retrofit (`suspend fun`), `lifecycleScope.launch`, dan `withContext(Dispatchers.IO)`.
- **Penanganan 3 State**: Satu blok `try / catch / finally` untuk state *Loading*, *Sukses*, dan *Error* (mode pesawat/offline).
- **Simulasi Proses Lama (`delay(3000)`)**: Tombol *Simulasi Lama (3s)* untuk membuktikan UI thread tetap responsif saat proses berjalan.

### 3. Pengembangan Tugas 2 (Logika Interaktif, Validasi & Navigasi)
- **Validasi Input 2 Kolom**: Memvalidasi judul tugas wajib diisi serta estimasi pengerjaan harus berupa angka $> 0$ menit dengan pesan error informatif.
- **Logika Interaktif Waktu & Beban Kerja**:
  - Menghitung waktu target tugas selesai: $(\text{Jam Mulai} + \text{Estimasi Menit}) \rightarrow \text{HH:mm WIB}$.
  - Mengklasifikasikan beban kerja & rekomendasi fokus (`when` expression):
    - $< 30$ mnt: *Tugas Ringan (Quick Win)*
    - $30 - 90$ mnt: *Tugas Sedang (Fokus Terarah)*
    - $> 90$ mnt: *Tugas Berat (Teknik Pomodoro: 25 mnt kerja, 5 mnt istirahat)*
- **Navigasi Layar Baru (`TaskDetailScreen`)**: Membawa hasil olahan data ke layar baru menggunakan **Navigation 3** (`NavKey`).
- **Integrasi Alarm HP (Implicit Intent)**: Tombol *Pasang Pengingat di Alarm HP* untuk menyetel alarm weker bawaan HP secara otomatis (`AlarmClock.ACTION_SET_ALARM`).

### 4. Manajemen Tugas Harian (CRUD)
- **Tambah Tugas & Rencana Baru**: Input judul, deskripsi, estimasi waktu, jam mulai, kategori, dan prioritas.
- **Tandai Selesai**: Checkbox interaktif dengan efek *strike-through* otomatis.
- **Hapus Tugas**: Menghapus tugas perorangan atau membersihkan seluruh tugas yang sudah tuntas dengan tombol *Hapus Tugas Selesai*.

### 5. Pengelompokan, Penyaringan & Penyimpanan Lokal
- **Filter Status & Kategori**: *Semua*, *Aktif*, *Selesai*, serta kategori (*Kuliah*, *Pribadi*, *Pekerjaan*, *Lainnya*).
- **Indikator Progres Real-Time**: Kartu progres dinamis (*LinearProgressIndicator*).
- **Penyimpanan Lokal**: Data tugas tersimpan permanen di penyimpanan internal perangkat (*SharedPreferences JSON*).

---

## 📁 Struktur Singkat Proyek
```plaintext
TodoListApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/to_dolist/
│   │       │   ├── MainActivity.kt           # Activity utama & inisialisasi aplikasi
│   │       │   ├── Navigation.kt             # Pengaturan navigasi layar (Navigation 3)
│   │       │   ├── NavigationKeys.kt         # Definisi rute NavKey (Main & TaskDetail)
│   │       │   ├── model/
│   │       │   │   ├── TodoItem.kt           # Data model tugas, prioritas & estimasi waktu
│   │       │   │   └── User.kt               # Data model pengguna dari JSONPlaceholder API
│   │       │   ├── network/
│   │       │   │   ├── ApiService.kt         # Endpoint Retrofit menggunakan suspend function
│   │       │   │   └── RetrofitClient.kt     # Singleton klien Retrofit
│   │       │   ├── data/
│   │       │   │   └── TodoStorage.kt        # Logika penyimpanan lokal (SharedPreferences JSON)
│   │       │   ├── util/
│   │       │   │   └── NotificationHelper.kt # Pengelola NotificationChannel & Notifikasi Lokal
│   │       │   ├── ui/
│   │       │   │   ├── main/
│   │       │   │   │   └── MainScreen.kt     # Layar Utama: daftar tugas, validasi, logika waktu
│   │       │   │   ├── detail/
│   │       │   │   │   └── TaskDetailScreen.kt # Layar Detail: alarm HP & notifikasi pengingat tugas
│   │       │   │   ├── users/
│   │       │   │   │   └── UserListActivity.kt # Layar Daftar Pengguna (Coroutine + Retrofit)
│   │       │   │   ├── device/
│   │       │   │   │   └── DeviceActivity.kt   # Layar Fitur Perangkat (Notifikasi, Kamera, Lokasi)
│   │       │   │   └── theme/                # Pengaturan tema, tipografi, dan warna
│   │       └── AndroidManifest.xml           # Konfigurasi manifest, izin & registrasi Activity
│   └── build.gradle.kts                      # Dependensi modul aplikasi
├── gradle/                                   # Konfigurasi Gradle Wrapper
├── build.gradle.kts                          # Konfigurasi Gradle Root
├── settings.gradle.kts                       # Pengaturan modul proyek
└── README.md                                 # Dokumentasi proyek
```

---

## 🛠️ Teknologi yang Digunakan
- **Bahasa Pemrograman**: Kotlin
- **UI Toolkit**: Jetpack Compose & Material Design 3
- **Asinkron & Networking**: Kotlin Coroutines (`kotlinx-coroutines-android`, `lifecycleScope`) & Retrofit 2 + Gson
- **Fitur Perangkat**: `NotificationCompat`, `ActivityResultContracts.TakePicturePreview`, `LocationManager`
- **Penyimpanan Lokal**: SharedPreferences dengan Serialisasi JSON
- **Build System**: Gradle 9.x dengan Kotlin DSL (`build.gradle.kts`)
- **Min SDK**: 24 (Android 7.0 Nougat ke atas)
- **Target SDK**: 36

---

## 🚀 Cara Menjalankan Aplikasi

### Di Android Studio:
1. Buka folder `TodoListApp` di **Android Studio**.
2. Sambungkan HP dengan kabel USB (aktifkan *USB Debugging* di *Opsi Pengembang*).
3. Klik tombol **Run (▶)** di toolbar atas.

### Menggunakan Terminal (ADB):
```bash
# Memberikan izin eksekusi script
chmod +x run_on_phone.sh

# Pasang dan buka langsung di layar HP
./run_on_phone.sh
```
