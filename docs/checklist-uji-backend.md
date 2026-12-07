# Checklist Uji Akhir Back End (BE-10)

Dokumen ini memverifikasi kesiapan Back End aplikasi **College Scheduler** (SQLite, integrasi Intent & Fragment, serta Web Service Android) sesuai acuan **PRD Bagian 9.3 & 9.4** dan **Aturan Bisnis (BR-1 s/d BR-5)**.

---

## 1. Hasil Audit Teknis Kode Back End

| No | Aspek Audit | Status | Hasil Pemeriksaan |
|---|---|---|---|
| 1.1 | Kebocoran `Cursor` / koneksi database SQLite | [x] Lolos | Seluruh `Cursor` pada `ClassDao`, `AssignmentDao`, `ExamDao`, `WorkTaskDao`, dan `OverviewDao` ditutup otomatis menggunakan `try-with-resources`. `SchedulerDbHelper` dikelola sebagai singleton di `InMemoryRepository` (diinisialisasi melalui `CollegeSchedulerApp`), dan `clearAll()` memakai transaksi `beginTransaction()` / `endTransaction()`. |
| 1.2 | Operasi jaringan & DB di *main thread* | [x] Lolos | Seluruh panggilan Retrofit (`ApiService.syncAll()`, `getClasses()`, `getAssignments()`, `getExams()`, `getTasks()`) menggunakan `.execute()` di `NETWORK_EXECUTOR` pada `SyncManager` dan mengembalikan hasil ke main thread via `DbExecutor.postToMain()`. Operasi SQLite pada Activity/Fragment dijalankan melalui `DbExecutor` agar tidak memblokir UI. |
| 1.3 | Lokalisasi teks ke `strings.xml` (BR-4) | [x] Lolos | Seluruh pesan status, validasi, error data tidak ditemukan (`error_class_not_found`, `error_item_not_found`), dan status sinkronisasi (`action_sync`, `sync_in_progress`, `sync_success`, `sync_error_offline`, `sync_error_server_unreachable`, `sync_error_failed`) tersimpan di `res/values/strings.xml` dalam Bahasa Indonesia. |

---

## 2. Skenario Uji SQLite & Persistensi Lokal (FR-1 s/d FR-6, US-9)

| No | Skenario Uji | Langkah Uji | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 2.1 | Kondisi awal bersih tanpa data dummy | Instal baru / hapus data aplikasi, lalu buka keempat tab. | Keempat tab (*Ringkasan*, *Kelas*, *Tugas*, *Ujian*) menampilkan *empty state* (tidak ada data dummy). | [ ] |
| 2.2 | CRUD Kelas di SQLite (FR-1) | Tambah kelas baru, ubah ruang/jam, lalu hapus via dialog konfirmasi. | Data tersimpan di tabel `classes`, terbarui saat diubah, dan hilang setelah dihapus. | [ ] |
| 2.3 | CRUD Tugas, Ujian, dan Pekerjaan (FR-2) | Tambah masing-masing item (termasuk lokasi pada Ujian), ubah, dan hapus. | Data tersimpan di tabel `assignments`, `exams`, dan `tasks` sesuai jenisnya. | [ ] |
| 2.4 | Status selesai permanen (FR-4, BR-3, BR-5) | Centang selesai pada Tugas, Ujian, dan Pekerjaan di *Ringkasan*, *Tugas*, dan *Ujian*. | Kolom `is_completed` diperbarui ke `1` di SQLite dan status tetap bertahan. | [ ] |
| 2.5 | Agregasi `OverviewDao` (FR-5) | Pastikan ada Tugas, Ujian, dan Pekerjaan, lalu buka tab *Ringkasan*. | Ketiganya tampil dalam satu daftar terurut tenggat terdekat. | [ ] |
| 2.6 | Persistensi setelah tutup aplikasi (FR-6, US-9) | Tutup paksa aplikasi (*force stop* / hapus dari *Recent Apps*), lalu buka ulang. | Seluruh data Kelas, Tugas, Ujian, Pekerjaan, dan status selesainya tetap ada dari SQLite. | [ ] |
| 2.7 | Instrumented Test DAO | Jalankan `.\gradlew.bat connectedDebugAndroidTest` pada emulator/perangkat. | `ClassDaoTest`, `AssignmentDaoTest`, `ExamDaoTest`, `WorkTaskDaoTest`, dan `OverviewDaoTest` lulus seluruhnya. | [ ] |

---

## 3. Skenario Uji Intent, Lifecycle Fragment, & Rotasi Layar

| No | Skenario Uji | Langkah Uji | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 3.1 | Sinkronisasi setelah tambah/ubah/hapus | Tambah, ubah, atau hapus item lewat `ClassFormActivity` / `ItemFormActivity`. | `setResult(RESULT_OK)` memicu `ActivityResultLauncher` (serta `onResume()`) untuk memuat ulang daftar SQLite secara otomatis. | [ ] |
| 3.2 | Mode edit dengan ID tidak ditemukan | Luncurkan `ClassFormActivity.newIntent(ctx, 99999L)` atau `ItemFormActivity.newIntent(ctx, TYPE_ASSIGNMENT, 99999L)`. | Muncul Toast `Data kelas tidak ditemukan` / `Data tidak ditemukan` dan Activity langsung `finish()` tanpa crash atau membuat data baru. | [ ] |
| 3.3 | Pertahankan state urut & filter saat rotasi | Di tab *Tugas* / *Ujian*, pilih urut `Nama` dan filter `Belum Selesai`, lalu putar layar. | `onSaveInstanceState` memulihkan `currentSort`, `currentFilter`, teks chip urut, pilihan chip filter, dan daftar tetap sesuai. | [ ] |
| 3.4 | Responsivitas UI & lifecycle guard | Lakukan navigasi cepat antar-tab atau kembali saat query DB berlangsung. | Tidak terjadi `IllegalStateException` atau ANR berkat `DbExecutor` dan guard `isAdded() && getView() != null`. | [ ] |

---

## 4. Skenario Uji Web Service (Online & Offline) (BR-1)

| No | Skenario Uji | Langkah Uji | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 4.1 | Sinkronisasi saat Offline / Mode Pesawat | Aktifkan Mode Pesawat, lalu tekan tombol **Sinkronkan** di toolbar `MainActivity`. | Muncul Toast `Tidak ada koneksi internet. Data tetap tersimpan secara lokal.` dan aplikasi tetap stabil. | [ ] |
| 4.2 | CRUD lokal saat Mode Pesawat | Tetap di Mode Pesawat, lakukan tambah, ubah, centang selesai, dan hapus data. | Seluruh fitur CRUD lokal SQLite tetap berjalan 100% normal tanpa error jaringan. | [ ] |
| 4.3 | Online tanpa server aktif | Aktifkan internet tanpa menjalankan server di `localhost:8080`, lalu tekan **Sinkronkan**. | Muncul Toast `Server tidak terjangkau. Data tetap tersimpan secara lokal.` tanpa *freeze* di main thread. | [ ] |
| 4.4 | Online dengan server aktif (`http://10.0.2.2:8080/`) | Jalankan mock/backend server lokal di port `8080`, lalu tekan **Sinkronkan**. | Muncul Toast `Sinkronisasi berhasil`, data baru dari server tersimpan ke SQLite, dan Fragment aktif langsung segar. | [ ] |

---

## 5. Verifikasi Definition of Done (PRD Bagian 9.4)

- [x] Kelas, Tugas, Ujian, dan Pekerjaan dapat ditambah, dilihat, diubah, dan dihapus melalui SQLite.
- [x] Item dapat diurutkan berdasarkan nama, tenggat/waktu ujian, dan mata kuliah.
- [x] Item dapat ditandai selesai dan difilter (Semua / Belum Selesai / Selesai).
- [x] Halaman Ringkasan menampilkan gabungan Tugas, Ujian, dan Pekerjaan dari `OverviewDao`.
- [x] Data tidak hilang setelah aplikasi ditutup dan dibuka ulang (`college_scheduler.db`).
- [x] Input tidak valid maupun ID edit yang tidak ditemukan menampilkan pesan error Bahasa Indonesia dari `strings.xml`.
- [x] Fitur Web Service (`ApiClient`, `ApiService`, `SyncManager`) tersedia tanpa mengganggu ketahanan *offline-first*.
