# College Scheduler

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-API%2024%20(Android%207.0)-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-API%2037-blue)
![Design](https://img.shields.io/badge/UI-Material%203-757575)

Aplikasi Android native untuk manajemen jadwal perkuliahan, tugas, ujian, dan daftar agenda (*to-do list*) akademik mahasiswa. Dibangun dengan arsitektur **offline-first** menggunakan penyimpanan lokal **SQLite**, dukungan **notifikasi & alarm tenggat tugas**, sinkronisasi REST API opsional, serta antarmuka **Material 3** berbahasa Indonesia.

---

## Daftar Isi

- [Fitur Utama](#-fitur-utama)
- [Teknologi & Pustaka](#-teknologi--pustaka)
- [Struktur Proyek](#-struktur-proyek)
- [Prasyarat & Instalasi](#-prasyarat--instalasi)
- [Cara Menjalankan](#-cara-menjalankan)
- [Izin Aplikasi](#-izin-aplikasi)
- [Pengujian & Kualitas Kode](#-pengujian--kualitas-kode)
- [Dokumentasi Terkait](#-dokumentasi-terkait)

---

## ✨ Fitur Utama

### 1. Ringkasan (*Overview*)
- **Daftar To-Do Terpadu:** Menggabungkan seluruh data **Tugas**, **Ujian**, dan **Pekerjaan Lain** dalam satu layar kronologis berdasarkan tenggat waktu terdekat.
- **Badge Tipe Berwarna:** Penanda visual yang kontras untuk membedakan Tugas, Ujian, dan Pekerjaan Lain.
- **Aksi Cepat:** Centang status selesai langsung dari daftar, ketuk item untuk mengubah, atau tekan lama untuk menghapus dengan dialog konfirmasi.

### 2. Jadwal Kelas (*Classes*)
- Menampilkan nama mata kuliah, hari kuliah, rentang jam (`HH:mm`), ruang kelas, seksi, dan dosen pengampu.
- Form interaktif dengan pemilih hari multi-pilihan dan pemilih jam 24 jam (`MaterialTimePicker`) beserta validasi urutan waktu.

### 3. Daftar Tugas (*Assignments*) & Alarm Tenggat
- Menampilkan nama tugas, mata kuliah terkait, serta tenggat waktu dalam format lokal Indonesia (`d MMM yyyy, HH:mm`).
- Mendukung **pengurutan** (Nama, Tenggat, Mata Kuliah) dan **penyaringan status** (`Semua`, `Belum Selesai`, `Selesai`).
- **Notifikasi & Alarm Tenggat Otomatis:**
  - Menjadwalkan alarm melalui `AlarmManager` saat tugas dibuat, diperbarui, atau dibuka kembali.
  - Memunculkan notifikasi berprioritas tinggi lengkap dengan nada alarm dan getar saat jam tenggat tiba.
  - Menyediakan tombol aksi **Tandai Selesai** langsung dari notifikasi.
  - Otomatis menjadwalkan ulang alarm aktif setelah perangkat restart (`BOOT_COMPLETED`).

### 4. Daftar Ujian (*Exams*)
- Mengelola jadwal ujian, mata kuliah, lokasi/ruang ujian, status pelaksanaan, serta fitur sortir dan filter yang konsisten.

### 5. Penyimpanan Lokal & Sinkronisasi
- **Offline-First SQLite:** Seluruh data tersimpan persisten di perangkat melalui `SchedulerDbHelper` dan DAO masing-masing entitas.
- **Sinkronisasi Web Service (Opsional):** Mendukung sinkronisasi manual melalui tombol **Sinkronkan** di toolbar menggunakan `Retrofit` dan `Gson` (`SyncManager`), tanpa mengganggu data lokal saat offline.
- **Proteksi Penghapusan:** Setiap aksi hapus wajib melewati dialog konfirmasi (`ConfirmDialog`).

---

## 🛠️ Teknologi & Pustaka

- **Bahasa Pemrograman:** Java (Source/Target Compatibility Java 11, Gradle JDK 17+)
- **Min SDK:** API 24 (Android 7.0)
- **Compile / Target SDK:** API 37
- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`)
- **UI & Komponen AndroidX:**
  - `androidx.appcompat:appcompat`
  - `com.google.android.material:material` (Material Design 3)
  - `androidx.constraintlayout:constraintlayout`
  - `androidx.activity:activity-ktx`
- **Jaringan & Serialisasi:**
  - `com.squareup.retrofit2:retrofit`
  - `com.squareup.retrofit2:converter-gson`
- **Database & Latar Belakang:** SQLite (`SQLiteOpenHelper`), `AlarmManager`, `BroadcastReceiver`, `NotificationCompat`
- **Pengujian:** JUnit 4, AndroidX Test (`ext-junit`), Espresso Core

---

## 📁 Struktur Proyek

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/myapplication/
│   ├── CollegeSchedulerApp.java         # Inisialisasi repository, channel notifikasi & alarm
│   ├── MainActivity.java                # Host navigasi BottomNavigationView, sync & izin notifikasi
│   ├── OverviewFragment.java            # Layar Ringkasan gabungan
│   ├── ClassesFragment.java             # Layar Daftar Kelas
│   ├── AssignmentsFragment.java         # Layar Daftar Tugas (sort & filter)
│   ├── ExamsFragment.java               # Layar Daftar Ujian (sort & filter)
│   ├── ClassFormActivity.java           # Form Tambah/Ubah Kelas
│   ├── ItemFormActivity.java            # Form Polimorfik (Tugas / Ujian / Pekerjaan)
│   ├── adapter/                         # Adapter RecyclerView (Class, Assignment, Exam, Overview)
│   ├── alarm/
│   │   ├── BootCompletedReceiver.java   # Reschedule alarm saat perangkat reboot
│   │   ├── DeadlineAlarmReceiver.java # Pemicu notifikasi alarm & aksi Tandai Selesai
│   │   ├── DeadlineAlarmScheduler.java# Penjadwalan & pembatalan AlarmManager
│   │   └── DeadlineNotificationHelper.java # Channel & builder notifikasi alarm
│   ├── data/
│   │   ├── InMemoryRepository.java      # Single Source of Truth (facade ke DAO + alarm)
│   │   ├── local/                       # SQLite DbHelper, Contract & DAO
│   │   └── remote/                      # Retrofit ApiClient, ApiService, SyncManager & SyncResponse
│   ├── model/                           # POJO Model (CourseClass, Assignment, Exam, WorkTask, OverviewItem)
│   └── util/                            # ConfirmDialog, DateFormatUtils, DbExecutor, ItemSorter, NetworkUtils, ValidationUtils
└── res/
    ├── drawable/                        # Ikon vektor Material & background badge
    ├── layout/                          # Layout XML Activity, Fragment, dan item RecyclerView
    ├── menu/                            # Menu BottomNavigation & Toolbar
    └── values/                          # strings.xml, colors.xml, dimens.xml, themes.xml
```

---

## 📋 Prasyarat & Instalasi

1. **Android Studio** (Ladybug atau versi lebih baru) dengan **Android SDK** terpasang.
2. **JDK 17** atau lebih baru.
3. Emulator Android (minimal **API 24**) atau perangkat fisik dengan **USB Debugging** aktif.

Clone repository lalu buka folder proyek Gradle (`college-scheduler/`):

```bash
git clone https://github.com/<username-anda>/<nama-repo>.git
cd <nama-repo>/college-scheduler
```

Pastikan file `local.properties` (tidak ikut ter-commit ke Git) sudah mengarah ke lokasi Android SDK lokal Anda, misalnya:

```properties
sdk.dir=C\:\\Users\\<User>\\AppData\\Local\\Android\\Sdk
```

---

## 🚀 Cara Menjalankan

### Melalui Android Studio
1. Pilih **File > Open** dan arahkan ke folder `college-scheduler/` (yang berisi `build.gradle.kts` dan `settings.gradle.kts`).
2. Tunggu proses **Gradle Sync** selesai.
3. Pilih emulator atau perangkat Android yang terhubung, lalu klik **Run** (`Shift + F10`).

### Melalui Terminal / PowerShell (Gradle CLI)

Jalankan perintah berikut dari dalam folder `college-scheduler/`:

**Windows PowerShell:**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat installDebug
```

**macOS / Linux:**
```bash
./gradlew installDebug
```

Untuk hanya membuat file APK Debug tanpa langsung meng-install:
```powershell
.\gradlew.bat assembleDebug
```
Hasil APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

---

## 🔐 Izin Aplikasi

Izin yang dideklarasikan di `AndroidManifest.xml`:
- `POST_NOTIFICATIONS` — Menampilkan notifikasi tenggat tugas pada Android 13+ (diminta saat runtime).
- `SCHEDULE_EXACT_ALARM` — Menjadwalkan alarm tepat pada jam tenggat tugas.
- `RECEIVE_BOOT_COMPLETED` — Menjadwalkan ulang alarm tugas aktif setelah perangkat menyala ulang.
- `VIBRATE` — Memberikan getaran saat alarm notifikasi berbunyi.
- `INTERNET` & `ACCESS_NETWORK_STATE` — Mendukung fitur sinkronisasi web service opsional.

---

## 🧪 Pengujian & Kualitas Kode

```powershell
# Menjalankan unit test lokal
.\gradlew.bat testDebugUnitTest

# Menjalankan Android Lint
.\gradlew.bat lintDebug
```

Unit test yang tersedia di `app/src/test/java/com/example/myapplication/`:
- `DeadlineAlarmSchedulerTest.java` — Pengujian parsing tanggal/jam tenggat alarm.
- `DateFormatUtilsTest.java` — Pengujian format tanggal dan waktu lokal Indonesia.
- `ItemSorterTest.java` — Pengujian logika pengurutan dan penyaringan item.
- `ValidationUtilsTest.java` — Pengujian validasi input form.
- `InMemoryRepositoryTest.java` — Pengujian operasi CRUD repository.

---

## 📚 Dokumentasi Terkait

- [Product Requirement Document (PRD)](brief/PRD-college-scheduler.md)
- [Brief Proyek](brief/brief-college-scheduler.md)
- [Desain Backend SQLite](docs/desain-backend-sqlite.md)
- [Catatan Serah Terima Back End](docs/serah-terima-backend.md)
- [Checklist Uji Front End](docs/checklist-uji-frontend.md)
- [Checklist Uji Back End](docs/checklist-uji-backend.md)
