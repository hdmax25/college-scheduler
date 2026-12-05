# College Scheduler: Rencana Task Back End

> Dokumen ini memecah pengerjaan **back end** menjadi task kecil yang bisa dikerjakan satu per satu bersama AI coding assistant, melanjutkan tahap **Front End** yang sudah selesai (`frontend-done`).
> Sumber: [brief-college-scheduler.md](file:///e:/pemrogramanbergerak/kelompok/college-scheduler/brief/brief-college-scheduler.md), [PRD-college-scheduler.md](file:///e:/pemrogramanbergerak/kelompok/college-scheduler/brief/PRD-college-scheduler.md) (v0.1), dan [serah-terima-backend.md](file:///e:/pemrogramanbergerak/kelompok/college-scheduler/docs/serah-terima-backend.md). Bahasa: Indonesia; istilah teknis tetap Inggris.

---

## 0. Cara Memakai Dokumen Ini

### 0.1 Batas front end dan back end (serta cakupan Web Service)

Pada tahap Front End, seluruh layar membaca data dari `InMemoryRepository` (data dummy di memori). Di tahap Back End ini, kita mengganti penyimpanan sementara tersebut dengan **SQLite murni (`SQLiteOpenHelper`)**, memastikan integrasi **Android Intent & Fragment** berjalan mulus dengan data persisten, lalu menambahkan **Web Service Android** di fase akhir.

| | Front end (selesai) | Back end (dokumen ini) |
|---|---|---|
| Isi | Layout XML, Activity/Fragment, adapter, navigasi, dialog, date/time picker, validasi form, empty state, teks Indonesia | **Database Android (SQLite)** dengan `SQLiteOpenHelper`, operasi CRUD & status selesai permanen, integrasi **Intent & Fragment** ke SQLite, serta **Web Service Android** (REST API / sinkronisasi) |
| Sumber data | `InMemoryRepository` (data dummy di memori) | SQLite lokal sebagai sumber utama (offline-ready) + sinkronisasi Web Service pada fase akhir |

> [!IMPORTANT]
> **Perubahan Aturan BR-1 PRD:** `PRD-college-scheduler.md` (Bagian 6.2 & BR-1) dan `docs/serah-terima-backend.md` sebelumnya melarang izin `INTERNET` dan komunikasi server. Sesuai kebutuhan proyek mata kuliah, fitur **Web Service Android** ditambahkan di fase akhir (BE-08 s/d BE-09) dan perubahan aturan BR-1 wajib dicatat di PRD pada BE-08 / BE-10. Selama BE-01 s/d BE-07, aplikasi tetap bekerja 100% lokal dengan SQLite.

### 0.2 Aturan umum untuk semua task

- Kerjakan **satu task per sesi AI**. Jangan lanjut sebelum build sukses dan *testing steps* lolos.
- Gunakan paket utama aplikasi yang sudah ada: `com.example.myapplication`.
- Pertahankan **kontrak API publik** yang tercatat di `docs/serah-terima-backend.md` agar layar UI (`ClassesFragment`, `AssignmentsFragment`, `ExamsFragment`, `OverviewFragment`, `ClassFormActivity`, `ItemFormActivity`) tidak perlu dirombak.
- Semua teks baru untuk pengguna (misalnya pesan error jaringan atau status sinkronisasi) wajib masuk ke `res/values/strings.xml` dan berbahasa Indonesia (BR-4).
- **Database Android:** gunakan **SQLite murni** (`SQLiteOpenHelper`, `SQLiteDatabase`, `ContentValues`, `Cursor`) sesuai kesepakatan arsitektur, **bukan Room**.
- **Web Service:** jangan hardcode kredensial rahasia di kode; gunakan URL konfigurasi/mock server yang jelas dan pastikan aplikasi tetap bisa berjalan offline jika server tidak terjangkau.
- **Sederhana dan mudah dijelaskan** (PRD Bagian 10): hindari over-engineering; struktur kode harus mudah dipresentasikan.
- Jangan merombak task sebelumnya tanpa memberi tahu. Jika perlu mengubah hasil task lama, sebutkan file dan alasannya.
- Setiap task punya baris **Acuan PRD / Serah Terima** di bagian Penjelasan agar mudah ditelusuri.

### 0.3 Prompt pembuka (tempel di awal setiap sesi AI)

```
Konteks: Saya mengerjakan tahap BACK END tugas kuliah aplikasi Android native
"College Scheduler" (Java, Android Studio, Gradle Kotlin DSL, minSdk 24, targetSdk 37)
pada paket com.example.myapplication.
Tahap Front End sudah selesai (tag frontend-done) dengan kontrak API repository
di docs/serah-terima-backend.md.
Keputusan arsitektur Back End:
1. Database lokal menggunakan SQLite murni (SQLiteOpenHelper + SQLiteDatabase), bukan Room.
2. Integrasi Intent dan Fragment mempertahankan layar yang sudah ada dan menyinkronkan
   lifecycle/reload data dengan SQLite.
3. Web Service Android (REST API / Retrofit) dikerjakan di fase akhir (BE-08 s/d BE-09)
   dengan tetap menjaga aplikasi aman saat offline.
Aturan: kerjakan hanya task yang saya minta, jangan merusak signature publik yang dipakai
layar Front End kecuali diminta di task terkait, semua teks UI baru di strings.xml dan
berbahasa Indonesia. Jika ada yang membingungkan atau bertentangan, JANGAN menebak:
berhenti dan tanyakan dengan format Masalah, Pilihan A/B/C, plus-minus tiap opsi,
Rekomendasi. Tunggu jawaban saya sebelum lanjut.
```

### 0.4 Daftar task

| Kode | Task | Fokus Utama | Acuan PRD / Serah Terima |
|---|---|---|---|
| BE-00 | Audit kontrak serah terima & desain skema SQLite | Persiapan & verifikasi | `docs/serah-terima-backend.md`; PRD 6.1, 11 |
| BE-01 | Kontrak skema & `SchedulerDbHelper` (SQLite) | Database Android (SQLite) | FR-6; US-9; `serah-terima-backend.md` §3 |
| BE-02 | CRUD SQLite untuk Kelas (`CourseClass`) | Database Android (SQLite) | FR-1; US-1; FR-6 |
| BE-03 | CRUD SQLite untuk Tugas (`Assignment`) & status selesai | Database Android (SQLite) | FR-2; FR-4; US-2, US-6; BR-3 |
| BE-04 | CRUD SQLite untuk Ujian (`Exam`) & Pekerjaan (`WorkTask`) | Database Android (SQLite) | FR-2; FR-4; US-3, US-4; BR-3, BR-5 |
| BE-05 | Agregasi Ringkasan (`OverviewItem`), urut & filter SQLite | Database Android (SQLite) | FR-3; FR-4; FR-5; US-5, US-7, US-8 |
| BE-06 | Migrasi repository & hapus data dummy in-memory | Database Android (SQLite) | FR-6; US-9; `serah-terima-backend.md` §1-2 |
| BE-07 | Integrasi Android Intent & Fragment lifecycle dengan SQLite | Android Intent & Fragment | FR-1 s/d FR-5; PRD 7.1, 8.1 |
| BE-08 | Persiapan Web Service: manifest, dependency & model API | Web Service Android | Pembaruan BR-1 PRD; PRD 11 |
| BE-09 | Implementasi Web Service & sinkronisasi dengan SQLite | Web Service Android | Pembaruan BR-1; PRD 10 (ketahanan offline) |
| BE-10 | Uji akhir back end, persistensi & pembaruan dokumen | Uji & Serah Terima | PRD 9.3, 9.4; FR-6; US-9 |

### 0.5 Alur git yang disarankan

Mulai dari branch `main` (yang sudah memiliki tag `frontend-done`). Buat satu branch per task dari `main`, kerjakan, jalankan *testing steps*, lalu merge kembali ke `main`. Setelah BE-10 selesai, beri tag `backend-done`.

---

## BE-00 Audit Kontrak Serah Terima dan Desain Skema SQLite

### 1. Judul
Verifikasi kontrak repository Front End, struktur model, dan rancangan tabel SQLite.

### 2. Sub bab detail
- 2.1 Audit metode di `InMemoryRepository.java` dan `docs/serah-terima-backend.md`
- 2.2 Audit field pada `CourseClass`, `Assignment`, `Exam`, `WorkTask`, dan `OverviewItem`
- 2.3 Rancangan skema tabel SQLite (nama tabel, nama kolom, tipe data, primary key)
- 2.4 Rencana penyesuaian BR-1 PRD untuk Web Service

### 3. Penjelasan
**Apa yang dilakukan:** Membaca seluruh file model (`CourseClass`, `Assignment`, `Exam`, `WorkTask`, `OverviewItem`) dan `InMemoryRepository.java` untuk memastikan tidak ada perbedaan dengan `docs/serah-terima-backend.md`, lalu mendokumentasikan skema tabel SQLite yang akan dibuat di BE-01.
**Supaya apa:** Memastikan skema SQLite 100% cocok dengan tipe data dan format string (`"yyyy-MM-dd HH:mm"` dan `"HH:mm"`) yang sudah dipakai layar Front End, sehingga migrasi berjalan mulus tanpa error tipe data.
**Acuan PRD / Serah Terima:** `docs/serah-terima-backend.md` (§2, §3, §4); PRD Bagian 6.1 (atribut data) dan Bagian 11.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-00: audit kontrak dan desain skema SQLite. Saya melampirkan
InMemoryRepository.java, semua file di folder model/, dan docs/serah-terima-backend.md.
Tolong:
(1) Verifikasi apakah semua metode di InMemoryRepository sudah sesuai dengan
    docs/serah-terima-backend.md.
(2) Rancang skema 4 tabel SQLite (classes, assignments, exams, tasks) lengkap
    dengan nama kolom, tipe data SQLite (INTEGER, TEXT), dan constraint (PRIMARY KEY
    AUTOINCREMENT, NOT NULL, DEFAULT) yang cocok dengan model Java saat ini.
(3) Catat penyesuaian yang diperlukan di PRD terkait penambahan Web Service (BR-1).
Jangan menulis kode implementasi dulu; buatkan rancangannya saja dalam bentuk
dokumen catatan desain.
```

### 5. File yang dibuat
- `docs/desain-backend-sqlite.md`: catatan audit kontrak repository, diagram/tabel skema SQLite (4 tabel), dan catatan rencana endpoint Web Service.

### 6. File yang diubah
- Tidak ada file kode yang diubah pada task ini.

### 7. Testing steps
1. Seluruh metode di `InMemoryRepository.java` tercatat lengkap di `docs/desain-backend-sqlite.md`.
2. Seluruh field model (`id`, `name`, `days`, `startTime`, `endTime`, `room`, `section`, `professor`, `dueDateTime`, `dateTime`, `course`, `location`, `isCompleted`) terpetakan ke kolom SQLite.
3. Tidak ada perubahan pada kode Java/XML yang membuat build gagal.

### 8. Branch dan commit message
- Branch: `chore/be-00-audit-desain-sqlite`
- Commit: `docs: add SQLite schema design and backend audit notes`

---

## BE-01 Kontrak Skema dan SchedulerDbHelper (SQLite)

### 1. Judul
Membuat kontrak database dan kelas `SQLiteOpenHelper`.

### 2. Sub bab detail
- 2.1 Membuat kelas kontrak tabel (`SchedulerContract.java`)
- 2.2 Membuat `SchedulerDbHelper.java` (turunan `SQLiteOpenHelper`)
- 2.3 Implementasi `onCreate` untuk 4 tabel dan `onUpgrade`

### 3. Penjelasan
**Apa yang dilakukan:** Membuat kelas kontrak yang menyimpan konstanta nama database (`college_scheduler.db`), versi database (`1`), serta nama tabel dan kolom untuk `classes`, `assignments`, `exams`, dan `tasks`. Lalu membuat `SchedulerDbHelper` yang mewarisi `SQLiteOpenHelper` untuk membuat keempat tabel tersebut saat aplikasi pertama kali dijalankan.
**Supaya apa:** Menghindari kesalahan ketik (*typo*) nama tabel/kolom di query SQL dan memusatkan struktur database di satu tempat.
**Acuan PRD / Serah Terima:** FR-6, US-9, `docs/serah-terima-backend.md` §3 (BR-3: status selesai disimpan di SQLite).

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-01: kontrak skema dan SQLiteOpenHelper. Berdasarkan docs/desain-backend-sqlite.md
(terlampir), buat:
1. data/local/SchedulerContract.java berisi konstanta DATABASE_NAME, DATABASE_VERSION,
   serta inner class Entry (implement BaseColumns) untuk tabel classes, assignments,
   exams, dan tasks.
2. data/local/SchedulerDbHelper.java yang extends SQLiteOpenHelper dengan onCreate()
   membuat ke-4 tabel tersebut dan onUpgrade() menangani pembaruan versi secara aman.
Belum perlu membuat method CRUD dulu. Jelaskan file yang dibuat dan langkah uji.
```

### 5. File yang dibuat
- `data/local/SchedulerContract.java`: konstanta nama tabel dan kolom SQLite.
- `data/local/SchedulerDbHelper.java`: kelas `SQLiteOpenHelper` untuk membuat dan mengelola database SQLite.

### 6. File yang diubah
- Tidak ada file layar atau repository yang diubah.

### 7. Testing steps
1. Build proyek sukses tanpa error kompilasi.
2. Buat unit test atau instrumen test sederhana (atau panggil `getWritableDatabase()` sementara di log) untuk memastikan `college_scheduler.db` berhasil dibuat.
3. Periksa melalui *App Inspection > Database Inspector* di Android Studio: keempat tabel (`classes`, `assignments`, `exams`, `tasks`) muncul dengan kolom yang sesuai.

### 8. Branch dan commit message
- Branch: `feature/be-01-sqlite-helper`
- Commit: `feat(db): add SQLite contract and SchedulerDbHelper`

---

## BE-02 Implementasi CRUD SQLite untuk Kelas (CourseClass)

### 1. Judul
Operasi simpan, baca, ubah, dan hapus SQLite untuk entitas Kelas.

### 2. Sub bab detail
- 2.1 Metode `insertClass` dan pengisian `id` auto-increment ke objek `CourseClass`
- 2.2 Metode `getAllClasses` dan `getClassById` dengan `Cursor`
- 2.3 Metode `updateClass` dan `deleteClass`

### 3. Penjelasan
**Apa yang dilakukan:** Membuat kelas DAO berbasis SQLite (`ClassDao.java` atau metode di `SchedulerDbHelper`) yang mengimplementasikan `getAllClasses()`, `getClassById(long id)`, `addClass(CourseClass)`, `updateClass(CourseClass)`, dan `deleteClass(long id)` menggunakan `ContentValues`, `Cursor`, dan query terparameter (`?` placeholder untuk mencegah SQL injection).
**Supaya apa:** Memenuhi FR-1 sisi back end sehingga data Kelas tersimpan permanen di perangkat.
**Acuan PRD / Serah Terima:** FR-1, US-1, FR-6, `docs/serah-terima-backend.md` §2.1.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-02: CRUD SQLite untuk CourseClass. Buat data/local/ClassDao.java yang menerima
SchedulerDbHelper dan mengimplementasikan operasi:
- getAllClasses(): List<CourseClass>
- getClassById(long id): CourseClass (return null jika tidak ada)
- addClass(CourseClass item): void (insert dan set id hasil insert() ke item)
- updateClass(CourseClass updated): boolean
- deleteClass(long id): boolean
Gunakan ContentValues, Cursor dengan try-finally/try-with-resources agar Cursor
selalu ditutup, dan selectionArgs (?) untuk keamanan query. Jangan ubah UI dulu.
```

### 5. File yang dibuat
- `data/local/ClassDao.java`: implementasi CRUD SQLite untuk tabel `classes`.

### 6. File yang diubah
- Tidak ada. (Opsional: `app/src/androidTest/...` jika menambahkan test DAO).

### 7. Testing steps
1. Build sukses.
2. Jalankan instrumented test (atau uji panggil DAO sementara):
   - Tambah `CourseClass` baru → `getId()` bernilai `> 0`.
   - `getAllClasses()` dan `getClassById(id)` mengembalikan data yang persis sama.
   - `updateClass(...)` mengembalikan `true` dan nilai baru terbaca.
   - `deleteClass(id)` mengembalikan `true` dan `getClassById(id)` mengembalikan `null`.

### 8. Branch dan commit message
- Branch: `feature/be-02-crud-sqlite-kelas`
- Commit: `feat(db): implement SQLite CRUD for CourseClass`

---

## BE-03 Implementasi CRUD SQLite untuk Tugas (Assignment) dan Status Selesai

### 1. Judul
Operasi CRUD SQLite dan persistensi status selesai untuk Tugas.

### 2. Sub bab detail
- 2.1 CRUD dasar Tugas (`getAllAssignments`, `getAssignmentById`, `addAssignment`, `updateAssignment`, `deleteAssignment`)
- 2.2 Persistensi `isCompleted` (`0` / `1` di SQLite) lewat `setAssignmentCompleted(long id, boolean isCompleted)`

### 3. Penjelasan
**Apa yang dilakukan:** Membuat `AssignmentDao.java` untuk menyimpan dan membaca `Assignment` di tabel `assignments`, termasuk konversi tipe `boolean isCompleted` ke kolom `INTEGER` (`1` untuk selesai, `0` untuk belum) serta metode khusus `setAssignmentCompleted`.
**Supaya apa:** Memenuhi FR-2 dan FR-4 (BR-3) untuk Tugas agar status centang selesai tidak hilang saat aplikasi ditutup.
**Acuan PRD / Serah Terima:** FR-2, FR-4, US-2, US-6, BR-3, `docs/serah-terima-backend.md` §2.2.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-03: CRUD SQLite untuk Assignment. Buat data/local/AssignmentDao.java dengan
pola yang sama seperti ClassDao.java, mengimplementasikan:
- getAllAssignments(): List<Assignment>
- getAssignmentById(long id): Assignment
- addAssignment(Assignment item): void (mengisi id hasil insert)
- updateAssignment(Assignment updated): boolean
- deleteAssignment(long id): boolean
- setAssignmentCompleted(long id, boolean isCompleted): boolean (update kolom is_completed)
Pastikan format dueDateTime ("yyyy-MM-dd HH:mm") disimpan utuh sebagai TEXT dan
Cursor selalu ditutup.
```

### 5. File yang dibuat
- `data/local/AssignmentDao.java`: implementasi CRUD SQLite untuk tabel `assignments`.

### 6. File yang diubah
- Tidak ada.

### 7. Testing steps
1. Build sukses.
2. Uji insert, read, update, delete `Assignment` lewat test DAO.
3. Uji `setAssignmentCompleted(id, true)` lalu baca kembali dengan `getAssignmentById(id)`: `isCompleted()` bernilai `true`. Ubah kembali ke `false`: terbaca `false`.

### 8. Branch dan commit message
- Branch: `feature/be-03-crud-sqlite-tugas`
- Commit: `feat(db): implement SQLite CRUD and completion state for Assignment`

---

## BE-04 Implementasi CRUD SQLite untuk Ujian (Exam) dan Pekerjaan (WorkTask)

### 1. Judul
Operasi CRUD SQLite untuk entitas Ujian dan Pekerjaan lain.

### 2. Sub bab detail
- 2.1 `ExamDao.java` (termasuk kolom `location` dan `isCompleted`)
- 2.2 `WorkTaskDao.java` (termasuk `isCompleted`)

### 3. Penjelasan
**Apa yang dilakukan:** Membuat `ExamDao.java` dan `WorkTaskDao.java` untuk melengkapi penyimpanan permanen seluruh entitas aplikasi. Pada `Exam`, pastikan field `location` (opsional, boleh kosong/null) dan `isCompleted` (BR-5) tersimpan dengan benar.
**Supaya apa:** Memenuhi FR-2, US-3, US-4, dan BR-3/BR-5 untuk Ujian dan Pekerjaan.
**Acuan PRD / Serah Terima:** FR-2, FR-4, US-3, US-4, BR-3, BR-5, `docs/serah-terima-backend.md` §2.3 & §2.4.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-04: CRUD SQLite untuk Exam dan WorkTask. Buat data/local/ExamDao.java dan
data/local/WorkTaskDao.java mengikuti pola AssignmentDao.java.
Pastikan ExamDao menyimpan field location (tangani nilai null/kosong dengan aman)
dan isCompleted (BR-5), serta menyediakan setExamCompleted(long id, boolean).
WorkTaskDao menyediakan CRUD penuh dan setTaskCompleted(long id, boolean).
```

### 5. File yang dibuat
- `data/local/ExamDao.java`: implementasi CRUD SQLite untuk tabel `exams`.
- `data/local/WorkTaskDao.java`: implementasi CRUD SQLite untuk tabel `tasks`.

### 6. File yang diubah
- Tidak ada.

### 7. Testing steps
1. Build sukses.
2. Uji CRUD penuh untuk `Exam` (dengan `location` terisi dan dengan `location` kosong/null) serta `setExamCompleted`.
3. Uji CRUD penuh untuk `WorkTask` serta `setTaskCompleted`.

### 8. Branch dan commit message
- Branch: `feature/be-04-crud-sqlite-ujian-pekerjaan`
- Commit: `feat(db): implement SQLite CRUD for Exam and WorkTask`

---

## BE-05 Agregasi Ringkasan (OverviewItem), Pengurutan, dan Filter di Level Data

### 1. Judul
Query agregasi `OverviewItem` serta dukungan urut dan filter di lapisan data.

### 2. Sub bab detail
- 2.1 Agregasi `getAllOverviewItems()` dari tabel `assignments`, `exams`, dan `tasks`
- 2.2 Dukungan query urut (`ORDER BY`) dan filter status (`WHERE is_completed = ?`) di DAO/Repository

### 3. Penjelasan
**Apa yang dilakukan:** Mengimplementasikan pengambilan data gabungan `OverviewItem` (Tugas + Ujian + Pekerjaan) dari SQLite—baik melalui query SQL `UNION ALL` di `SchedulerDbHelper`/DAO maupun penggabungan dari `AssignmentDao`, `ExamDao`, dan `WorkTaskDao`—serta menambahkan metode query terurut/terfilter di DAO jika dibutuhkan agar pengurutan dan penyaringan efisien.
**Supaya apa:** Memenuhi FR-3, FR-4, dan FR-5 di lapisan data permanen, sesuai catatan di `docs/serah-terima-backend.md` §2.5.
**Acuan PRD / Serah Terima:** FR-3, FR-4, FR-5, US-5, US-7, US-8, `docs/serah-terima-backend.md` §2.5.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-05: agregasi OverviewItem serta query urut dan filter. Baca
OverviewItem.java, ItemSorter.java, dan docs/serah-terima-backend.md §2.5.
Implementasikan:
1. Metode getAllOverviewItems() di lapisan database/DAO yang menggabungkan data dari
   tabel assignments, exams, dan tasks menjadi List<OverviewItem> (urut awal
   berdasarkan tanggal/tenggat terdekat).
2. Opsional/pendukung: metode query dengan parameter urut (nama, tenggat, mata kuliah)
   dan filter status (semua, selesai, belum selesai) pada AssignmentDao/ExamDao,
   tanpa merusak metode getAll*() yang sudah ada.
```

### 5. File yang dibuat
- Tidak ada file wajib baru (atau `data/local/OverviewDao.java` jika dipisah agar rapi).

### 6. File yang diubah
- `AssignmentDao.java`, `ExamDao.java` (jika menambah metode query filter/sort).
- `SchedulerDbHelper.java` atau `OverviewDao.java` untuk agregasi `OverviewItem`.

### 7. Testing steps
1. Build sukses.
2. Masukkan 1 Assignment, 1 Exam, dan 1 WorkTask ke SQLite: `getAllOverviewItems()` mengembalikan 3 `OverviewItem` dengan tipe (`TYPE_ASSIGNMENT`, `TYPE_EXAM`, `TYPE_TASK`) dan tenggat yang benar.
3. Uji urutan tenggat terdekat: item dengan tanggal lebih awal muncul di indeks lebih kecil.

### 8. Branch dan commit message
- Branch: `feature/be-05-overview-sort-filter`
- Commit: `feat(db): add OverviewItem aggregation and query sort/filter`

---

## BE-06 Migrasi Repository dan Penghapusan Data Dummy

### 1. Judul
Menghubungkan `InMemoryRepository` (atau mengganti implementasi internalnya) ke SQLite secara penuh.

### 2. Sub bab detail
- 2.1 Mengganti isi `InMemoryRepository` agar memanggil DAO SQLite
- 2.2 Inisialisasi `Context` aplikasi untuk `SchedulerDbHelper`
- 2.3 Menghapus data dummy `initSampleData()` dan `AtomicLong` counter
- 2.4 Menjaga keamanan thread dan kompatibilitas signature publik

### 3. Penjelasan
**Apa yang dilakukan:** Mengubah implementasi internal `InMemoryRepository` (atau membuat `SchedulerRepository` yang mewarisi/menggantikan isi `InMemoryRepository`) agar seluruh panggilan CRUD, `set*Completed`, dan `getAllOverviewItems()` langsung membaca dan menulis ke SQLite. Karena `SQLiteOpenHelper` membutuhkan `Context`, inisialisasi `InMemoryRepository.init(Context)` dipanggil dari kelas `Application` (atau `MainActivity` / `getApplicationContext()` sebelum akses pertama). Data dummy statis dihapus sehingga aplikasi baru dimulai dalam kondisi kosong ("Belum ada data") atau terisi data sungguhan pengguna.
**Supaya apa:** Seluruh layar Front End langsung mendapatkan persistensi SQLite permanen tanpa harus mengubah pemanggilan metode di 6 layar UI.
**Acuan PRD / Serah Terima:** FR-6, US-9, `docs/serah-terima-backend.md` §1, §2, §3.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-06: migrasi repository ke SQLite. Baca InMemoryRepository.java, MainActivity.java,
ClassFormActivity.java, ItemFormActivity.java, dan ke-4 Fragment.
Ganti implementasi internal InMemoryRepository agar tidak lagi memakai ArrayList dummy
dan AtomicLong, melainkan memanggil ClassDao, AssignmentDao, ExamDao, WorkTaskDao, dan
OverviewDao (SQLite).
Aturan penting:
- Pertahankan seluruh signature metode publik di InMemoryRepository agar tidak ada
  error kompilasi di Fragment/Activity.
- Tambahkan cara inisialisasi Context yang aman (misal kelas CollegeSchedulerApp
  extends Application yang didaftarkan di AndroidManifest.xml, atau init(Context)).
- Hapus initSampleData() sehingga data benar-benar berasal dari SQLite.
Jelaskan cara inisialisasi Context yang dipilih dan langkah ujinya.
```

### 5. File yang dibuat
- `CollegeSchedulerApp.java` (opsional/disarankan): kelas `Application` untuk menginisialisasi repository dengan `applicationContext` sejak aplikasi diluncurkan.

### 6. File yang diubah
- `data/InMemoryRepository.java`: mengganti penyimpanan `ArrayList` in-memory dengan panggilan ke DAO SQLite.
- `AndroidManifest.xml`: mendaftarkan `android:name=".CollegeSchedulerApp"` (jika menggunakan kelas `Application`).

### 7. Testing steps
1. Build sukses tanpa mengubah signature publik yang dipanggil UI.
2. Jalankan aplikasi di emulator (hapus/uninstall aplikasi lama dulu agar bersih): semua daftar menampilkan kondisi kosong ("Belum ada data").
3. Tambah 1 Kelas, 1 Tugas, 1 Ujian, dan 1 Pekerjaan, lalu centang selesai pada Tugas.
4. **Tutup paksa (Force Stop / swipe dari Recents) aplikasi**, lalu buka kembali: seluruh data dan status centang **tetap ada** (FR-6, US-9, BR-3).

### 8. Branch dan commit message
- Branch: `feature/be-06-migrasi-repository-sqlite`
- Commit: `feat(data): replace in-memory dummy data with SQLite persistence`

---

## BE-07 Integrasi Android Intent dan Fragment Lifecycle dengan SQLite

### 1. Judul
Sinkronisasi Android Intent, navigasi Activity/Fragment, dan pemuatan ulang data SQLite.

### 2. Sub bab detail
- 2.1 Audit dan perkuat passing data via `Intent` (`EXTRA_CLASS_ID`, `EXTRA_ITEM_TYPE`, `EXTRA_ITEM_ID`)
- 2.2 Pembaruan daftar otomatis saat kembali dari Form Activity (`ActivityResultLauncher` / `onResume`)
- 2.3 Pengelolaan state Fragment (rotasi layar, perpindahan tab BottomNavigation, penghapusan dari mode edit)
- 2.4 Eksekusi operasi database agar tidak memblokir UI (background thread / executor bila diperlukan)

### 3. Penjelasan
**Apa yang dilakukan:** Memastikan seluruh alur **Android Intent** dan **Fragment** terintegrasi rapi dengan SQLite:
- Saat user menekan tambah atau klik item di `ClassesFragment`, `AssignmentsFragment`, `ExamsFragment`, atau `OverviewFragment`, `Intent` mengirim ID/jenis item ke `ClassFormActivity` atau `ItemFormActivity`.
- Saat `ClassFormActivity` / `ItemFormActivity` selesai menyimpan, mengubah, atau menghapus data di SQLite, Fragment pemanggil langsung menyegarkan RecyclerView dan kondisi kosong/filter secara konsisten.
- Menangani kasus edge seperti item yang dihapus dari luar/form sehingga `getClassById(id)` mengembalikan `null` (menutup form dengan aman dan menampilkan pesan di `strings.xml`), serta menjaga status filter/sort Fragment saat rotasi layar (`onSaveInstanceState`).
**Supaya apa:** Menghilangkan bug data basi (*stale data*) antar Fragment/Activity setelah memakai database nyata dan memastikan siklus hidup Android (Intent + Fragment) berjalan stabil.
**Acuan PRD / Serah Terima:** FR-1 s/d FR-5, PRD 7.1 (Alur Utama), PRD 8.1, `docs/serah-terima-backend.md` §3 no. 5.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-07: integrasi Android Intent dan Fragment lifecycle dengan SQLite.
Saya melampirkan MainActivity.java, ClassFormActivity.java, ItemFormActivity.java,
ClassesFragment.java, AssignmentsFragment.java, ExamsFragment.java, dan OverviewFragment.java.
Periksa dan perkuat:
1. Alur Intent (EXTRA_CLASS_ID, EXTRA_ITEM_TYPE, EXTRA_ITEM_ID) dan ActivityResultLauncher
   atau onResume() agar daftar di setiap Fragment selalu sinkron dengan SQLite setelah
   tambah/ubah/hapus.
2. Penanganan aman jika data tidak ditemukan di SQLite saat membuka mode edit (tampilkan
   pesan dari strings.xml dan finish()).
3. Pertahankan state pilihan urut & filter pada Fragment saat rotasi layar
   (onSaveInstanceState).
4. Jika ada operasi DB berat, pastikan aman terhadap main thread tanpa merusak
   responsivitas UI.
Jelaskan perubahan di tiap Fragment/Activity dan berikan langkah uji.
```

### 5. File yang dibuat
- Tidak ada file wajib baru.

### 6. File yang diubah
- `ClassesFragment.java`, `AssignmentsFragment.java`, `ExamsFragment.java`, `OverviewFragment.java`: sinkronisasi reload SQLite dan `onSaveInstanceState` untuk filter/sort.
- `ClassFormActivity.java`, `ItemFormActivity.java`: validasi hasil `get*ById` dari SQLite dan `setResult(RESULT_OK)`.
- `res/values/strings.xml`: pesan error jika item tidak ditemukan di database.

### 7. Testing steps
1. Tambah, ubah, dan hapus data di tiap layar: daftar langsung terbarui tanpa perlu berpindah tab.
2. Centang selesai di `OverviewFragment`, lalu pindah ke `AssignmentsFragment` / `ExamsFragment`: status langsung sinkron.
3. Aktifkan filter "Belum selesai" di `AssignmentsFragment`, lalu putar layar (rotate): pilihan filter tetap bertahan dan data dari SQLite tetap sesuai.
4. Uji membuka form edit dengan ID yang tidak ada (via test/simulasi): aplikasi tidak crash dan kembali ke daftar dengan pesan yang jelas.

### 8. Branch dan commit message
- Branch: `feature/be-07-intent-fragment-sqlite`
- Commit: `fix(ui): sync Fragment lifecycle and Intent results with SQLite`

---

## BE-08 Persiapan Web Service Android: Permission, Konfigurasi, dan Model API

### 1. Judul
Konfigurasi jaringan, library Web Service, dan pembaruan dokumen BR-1 PRD.

### 2. Sub bab detail
- 2.1 Menambahkan library Web Service (Retrofit + Gson converter) di Gradle
- 2.2 Menambahkan permission `INTERNET` dan `ACCESS_NETWORK_STATE` di `AndroidManifest.xml`
- 2.3 Membuat `ApiClient.java`, `ApiService.java`, dan DTO JSON (atau memanfaatkan model yang ada dengan anotasi Gson)
- 2.4 Mencatat pengecualian/perubahan BR-1 di `PRD-college-scheduler.md`

### 3. Penjelasan
**Apa yang dilakukan:** Menyiapkan fondasi **Web Service Android** menggunakan Retrofit (atau `HttpURLConnection` jika tanpa library tambahan—tanyakan/pilih Retrofit sebagai standar industri Android). Menambahkan dependensi di `gradle/libs.versions.toml` dan `app/build.gradle.kts`, menambahkan permission `INTERNET` & `ACCESS_NETWORK_STATE` di `AndroidManifest.xml`, serta membuat interface endpoint REST (`GET`/`POST`/`PUT`/`DELETE`) dan konfigurasi `BASE_URL`.
**Supaya apa:** Memisahkan definisi kontrak HTTP/JSON dari logika database lokal SQLite sehingga mudah diuji dengan mock server atau backend REST sungguhan.
**Acuan PRD / Serah Terima:** Pembaruan aturan BR-1 PRD (dari offline-only menjadi offline-first dengan sinkronisasi Web Service); PRD Bagian 11 (cek versi library resmi).

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-08: persiapan Web Service Android. Saya melampirkan gradle/libs.versions.toml,
app/build.gradle.kts, dan AndroidManifest.xml.
Lakukan:
1. Tambahkan dependency Retrofit dan Gson converter (gunakan versi stabil yang cocok
   dengan AGP 9.4.1 / minSdk 24 / Java 11; jika perlu konfirmasi BASE_URL atau library,
   tanyakan dulu).
2. Tambahkan permission INTERNET dan ACCESS_NETWORK_STATE di AndroidManifest.xml.
3. Buat package data/remote/ berisi ApiClient.java, ApiService.java (endpoint CRUD
   untuk classes, assignments, exams, tasks), dan kelas wrapper/DTO jika diperlukan.
4. Buat catatan perubahan aturan BR-1 untuk PRD.
Jangan jalankan sinkronisasi ke UI dulu; cukup siapkan layer remote-nya.
```

### 5. File yang dibuat
- `data/remote/ApiClient.java`: konfigurasi singleton Retrofit + `BASE_URL`.
- `data/remote/ApiService.java`: interface endpoint REST API (`Call<...>`).
- `data/remote/SyncResponse.java` (opsional): DTO respons API jika format server membungkus data.

### 6. File yang diubah
- `gradle/libs.versions.toml` dan `app/build.gradle.kts`: menambahkan Retrofit & Gson.
- `app/src/main/AndroidManifest.xml`: menambahkan permission `INTERNET` dan `ACCESS_NETWORK_STATE` (serta `usesCleartextTraffic="true"` hanya jika menguji server HTTP lokal).
- `brief/PRD-college-scheduler.md`: mencatat pembaruan BR-1 (penambahan Web Service).

### 7. Testing steps
1. Gradle sync dan build proyek sukses tanpa konflik dependensi.
2. `AndroidManifest.xml` memuat `INTERNET` dan `ACCESS_NETWORK_STATE`.
3. `ApiClient.getService()` dapat diinstansiasi tanpa exception.

### 8. Branch dan commit message
- Branch: `feature/be-08-persiapan-web-service`
- Commit: `feat(network): add Retrofit setup, manifest permissions, and API service`
- Commit: `docs: update PRD BR-1 for Web Service integration`

---

## BE-09 Implementasi Web Service dan Sinkronisasi dengan SQLite

### 1. Judul
Sinkronisasi data antara SQLite lokal dan Web Service REST API.

### 2. Sub bab detail
- 2.1 Membuat `NetworkUtils.java` untuk cek ketersediaan koneksi internet
- 2.2 Membuat `SyncManager.java` (tarik data dari server ke SQLite & kirim perubahan lokal ke server)
- 2.3 Eksekusi di background thread (callback ke main thread) agar tidak terjadi `NetworkOnMainThreadException`
- 2.4 Pemicu sinkronisasi dan penanganan error (offline/timeout) dengan pesan Bahasa Indonesia di `strings.xml`

### 3. Penjelasan
**Apa yang dilakukan:** Mengimplementasikan logika sinkronisasi antara database SQLite dan `ApiService`. Aplikasi tetap menjadikan SQLite sebagai sumber utama (*offline-first*): jika perangkat offline atau server gagal dihubungi, aplikasi tidak crash dan tetap menampilkan data SQLite dengan pesan informatif berbahasa Indonesia. Saat online dan sinkronisasi dipicu (misalnya lewat tombol sinkronisasi di toolbar/menu `MainActivity` atau saat aplikasi dibuka), `SyncManager` melakukan request HTTP di background thread lalu memperbarui SQLite dan UI.
**Supaya apa:** Memenuhi kebutuhan komponen **Web Service Android** secara nyata sekaligus menjaga keandalan aplikasi saat tidak ada internet.
**Acuan PRD / Serah Terima:** Pembaruan BR-1 PRD; BR-4 (teks Indonesia di `strings.xml`); PRD Bagian 10 (sederhana dan andal).

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-09: implementasi sinkronisasi Web Service dengan SQLite.
Gunakan ApiClient dan ApiService dari BE-08 serta InMemoryRepository (SQLite) dari BE-06.
Buat:
1. util/NetworkUtils.java untuk mengecek koneksi internet aktif.
2. data/remote/SyncManager.java yang menjalankan sinkronisasi (upload/download atau
   fetch-and-cache ke SQLite) di background thread dan mengembalikan hasil sukses/gagal
   ke UI via callback di main thread.
3. Tambahkan aksi/tombol "Sinkronkan" pada toolbar/menu MainActivity (teks di strings.xml)
   yang memicu SyncManager, menampilkan status berhasil atau pesan error Indonesia jika
   offline/server tidak tersedia, lalu menyegarkan Fragment yang sedang aktif.
Pastikan semua fitur CRUD lokal tetap berjalan normal saat mode pesawat (offline).
```

### 5. File yang dibuat
- `util/NetworkUtils.java`: pengecekan konektivitas jaringan.
- `data/remote/SyncManager.java`: logika sinkronisasi SQLite ↔ REST API di background thread.

### 6. File yang diubah
- `MainActivity.java` dan menu toolbar terkait: menambahkan tombol/aksi Sinkronkan dan callback pembaruan Fragment.
- `res/values/strings.xml`: teks tombol sinkronisasi, pesan sukses, pesan sedang offline, dan pesan gagal koneksi.

### 7. Testing steps
1. **Mode Offline (Airplane Mode):** tekan tombol Sinkronkan → muncul pesan ramah berbahasa Indonesia bahwa perangkat sedang offline; aplikasi tidak crash dan data SQLite tetap bisa ditambah/ubah/hapus.
2. **Mode Online (dengan mock/local REST server seperti JSON Server / Mockoon / Postman Mock):** tekan tombol Sinkronkan → data dari server masuk ke SQLite dan langsung tampil di layar, dan data lokal terkirim ke server tanpa `NetworkOnMainThreadException`.
3. Tutup dan buka kembali aplikasi setelah sinkronisasi: data hasil sinkronisasi tetap tersimpan di SQLite.

### 8. Branch dan commit message
- Branch: `feature/be-09-sinkronisasi-web-service`
- Commit: `feat(sync): implement Web Service sync manager with SQLite fallback`

---

## BE-10 Uji Akhir Back End, Persistensi, dan Dokumentasi

### 1. Judul
Pengujian menyeluruh Back End (SQLite, Intent, Fragment, Web Service) dan serah terima akhir.

### 2. Sub bab detail
- 2.1 Uji seluruh Acceptance Criteria PRD 9.3 (FR-1 s/d FR-6) dengan persistensi permanen
- 2.2 Uji skenario ekstrem (database kosong, rotate layar saat form/sync, mode offline vs online)
- 2.3 Melengkapi `docs/checklist-uji-backend.md` dan memperbarui `README.md` serta `PRD-college-scheduler.md`

### 3. Penjelasan
**Apa yang dilakukan:** Menguji seluruh alur aplikasi end-to-end setelah Back End selesai, memastikan semua kriteria di `PRD-college-scheduler.md` Bagian 9.3 & 9.4 lolos (termasuk data tetap ada setelah aplikasi ditutup penuh), memverifikasi Web Service dan fallback offline, serta mendokumentasikan hasilnya.
**Supaya apa:** Menjadi gerbang penyelesaian proyek ("aplikasi siap presentasi/dikumpulkan") sesuai seluruh syarat Front End dan Back End.
**Acuan PRD / Serah Terima:** PRD Bagian 9.3, 9.4 (Definition of Done), FR-6, US-9, BR-1 (terbaru), BR-2, BR-3, BR-4, BR-5.

### 4. Prompt AI
```
[Tempel prompt pembuka]
Task BE-10: audit dan uji akhir Back End. Saya melampirkan checklist PRD Bagian 9.3 & 9.4,
SchedulerDbHelper.java, InMemoryRepository.java, dan SyncManager.java.
Periksa:
(1) Apakah ada potensi kebocoran Cursor / database connection yang belum ditutup.
(2) Apakah ada operasi jaringan yang berpotensi berjalan di main thread.
(3) Apakah semua teks baru sudah berada di strings.xml dan berbahasa Indonesia.
(4) Buatkan file docs/checklist-uji-backend.md berisi skenario uji untuk SQLite,
    Intent & Fragment, serta Web Service (online & offline).
Jangan menambah fitur baru; hanya perbaikan kecil jika ditemukan bug pada audit.
```

### 5. File yang dibuat
- `docs/checklist-uji-backend.md`: daftar skenario dan hasil uji akhir Back End.

### 6. File yang diubah
- File DAO / `SyncManager.java` / `strings.xml` (hanya jika audit menemukan bug atau teks tertinggal).
- `README.md`: memperbarui status menjadi "Front End & Back End selesai (SQLite + Web Service)".
- `brief/PRD-college-scheduler.md`: mencentang Definition of Done (Bagian 9.4) dan mencatat riwayat pembaruan di Bagian 15.

### 7. Testing steps
1. Uji seluruh skenario di `docs/checklist-uji-backend.md` dan pastikan semua tercentang lulus.
2. Tambah Kelas, Tugas, Ujian, dan Pekerjaan → tandai selesai → tutup paksa aplikasi → buka ulang: semua data dan status selesai tetap ada.
3. Uji urut, filter, ubah, dan hapus (dengan dialog konfirmasi): semua perubahan langsung tersimpan permanen di SQLite.
4. Uji sinkronisasi Web Service dalam kondisi online dan offline: berjalan stabil tanpa crash.
5. Jalankan *Lint* (Analyze > Inspect Code): tidak ada error fatal atau teks hardcoded.

### 8. Branch dan commit message
- Branch: `chore/be-10-audit-akhir-backend`
- Commit: `fix(backend): resolve audit findings on DB and sync`
- Commit: `docs: add backend test checklist and update project status`
- Setelah merge ke `main`: beri tag `backend-done` (`git tag backend-done`).

---

## Lampiran A. Rancangan Skema Tabel SQLite (`college_scheduler.db`)

Pemetaan langsung dari model Java yang sudah ada di `com.example.myapplication.model`:

| Tabel | Kolom SQLite | Tipe SQLite | Keterangan / Field Model |
|---|---|---|---|
| `classes` | `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `CourseClass.id` |
| | `name` | `TEXT NOT NULL` | `CourseClass.name` |
| | `days` | `TEXT` | `CourseClass.days` |
| | `start_time` | `TEXT` | `CourseClass.startTime` (`"HH:mm"`) |
| | `end_time` | `TEXT` | `CourseClass.endTime` (`"HH:mm"`) |
| | `room` | `TEXT` | `CourseClass.room` |
| | `section` | `TEXT` | `CourseClass.section` |
| | `professor` | `TEXT` | `CourseClass.professor` |
| `assignments` | `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `Assignment.id` |
| | `name` | `TEXT NOT NULL` | `Assignment.name` |
| | `due_date_time` | `TEXT NOT NULL` | `Assignment.dueDateTime` (`"yyyy-MM-dd HH:mm"`) |
| | `course` | `TEXT NOT NULL` | `Assignment.course` |
| | `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `Assignment.isCompleted` (`0`/`1`) |
| `exams` | `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `Exam.id` |
| | `name` | `TEXT NOT NULL` | `Exam.name` |
| | `date_time` | `TEXT NOT NULL` | `Exam.dateTime` (`"yyyy-MM-dd HH:mm"`) |
| | `course` | `TEXT NOT NULL` | `Exam.course` |
| | `location` | `TEXT` | `Exam.location` |
| | `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `Exam.isCompleted` (`0`/`1`) |
| `tasks` | `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `WorkTask.id` |
| | `name` | `TEXT NOT NULL` | `WorkTask.name` |
| | `due_date_time` | `TEXT NOT NULL` | `WorkTask.dueDateTime` (`"yyyy-MM-dd HH:mm"`) |
| | `course` | `TEXT NOT NULL` | `WorkTask.course` |
| | `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `WorkTask.isCompleted` (`0`/`1`) |

---

## Lampiran B. Kriteria Selesai (PRD 9.4) yang Dicakup Back End

| Kriteria | Cakupan Back End |
|---|---|
| Tambah, lihat, ubah, hapus Kelas, Tugas, Ujian, Pekerjaan (FR-1, FR-2) | Persistensi SQLite di BE-02, BE-03, BE-04, BE-06, BE-07 |
| Urut berdasarkan nama, tenggat, mata kuliah (FR-3) | Dukungan query/agregasi di BE-05, sinkronisasi Fragment di BE-07 |
| Tandai selesai dan filter (FR-4, BR-3) | Persistensi kolom `is_completed` di BE-03, BE-04, BE-05 |
| Halaman Ringkasan (FR-5) | Agregasi `OverviewItem` dari SQLite di BE-05, BE-07 |
| Data tidak hilang saat aplikasi ditutup (FR-6, US-9) | `SchedulerDbHelper` & penghapusan dummy di BE-01 s/d BE-06 |
| Sinkronisasi Web Service & ketahanan offline (pembaruan BR-1) | `ApiClient`, `ApiService`, `SyncManager` di BE-08, BE-09 |

---

## Lampiran C. Penelusuran User Story & Aturan Bisnis ke Task Back End

| User Story / Aturan | Task Back End |
|---|---|
| US-1 CRUD Kelas | BE-02, BE-06, BE-07 |
| US-2 CRUD Tugas | BE-03, BE-06, BE-07 |
| US-3 CRUD Ujian | BE-04, BE-06, BE-07 |
| US-4 CRUD Pekerjaan | BE-04, BE-06, BE-07 |
| US-5 Urut item | BE-05, BE-07 |
| US-6 Tandai selesai | BE-03, BE-04, BE-06, BE-07 |
| US-7 Filter selesai/belum | BE-05, BE-07 |
| US-8 Halaman Ringkasan | BE-05, BE-06, BE-07 |
| US-9 Data tetap ada setelah aplikasi ditutup | BE-01 s/d BE-06, BE-10 |
| BR-1 (Diperbarui: Offline-first + Web Service sync) | BE-08, BE-09, BE-10 |
| BR-3 Status selesai permanen | BE-03, BE-04, BE-06 |
| BR-4 Antarmuka Indonesia di `strings.xml` | BE-07, BE-09, BE-10 |
| BR-5 Status selesai pada Ujian | BE-04, BE-06 |
