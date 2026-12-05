# Desain Back End SQLite & Audit Kontrak Serah Terima (BE-00)

Dokumen ini berisi hasil audit kontrak Front End (`InMemoryRepository.java` dan model data) terhadap `docs/serah-terima-backend.md`, rancangan skema database SQLite (`college_scheduler.db`) untuk BE-01 s/d BE-06, serta rencana penyesuaian aturan bisnis BR-1 pada PRD untuk integrasi Web Service (BE-08 s/d BE-09).

> **Status:** Catatan desain (BE-00). Tidak ada perubahan kode Java/XML pada tahap ini.

---

## 1. Audit Metode `InMemoryRepository.java` vs `docs/serah-terima-backend.md`

Audit dilakukan dengan membandingkan seluruh metode publik pada `app/src/main/java/com/example/myapplication/data/InMemoryRepository.java` terhadap kontrak di `docs/serah-terima-backend.md` (§2.1 s/d §2.5).

### 1.1 Ringkasan Hasil Audit

- **Singleton:** `InMemoryRepository.getInstance()` (`public static synchronized`) — **Sesuai**.
  - *Catatan migrasi BE-06:* Saat beralih ke SQLite (`SQLiteOpenHelper`), `InMemoryRepository` akan membutuhkan `Context` (misalnya melalui `init(Context)` saat `Application`/`MainActivity` dimulai atau `getInstance(Context)`) sambil menjaga signature metode CRUD tetap identik.
- **Total Metode Kontrak:** Seluruh **24 metode** CRUD dan agregasi yang tercantum pada `docs/serah-terima-backend.md` tersedia di `InMemoryRepository.java` dengan nama, tipe parameter, dan tipe kembalian yang **100% sesuai**.

### 1.2 Tabel Verifikasi Metode

#### A. Entitas Kelas (`CourseClass`) — §2.1
| Metode di `InMemoryRepository.java` | Parameter | Return Type | Status Audit |
|---|---|---|---|
| `getAllClasses()` | `-` | `List<CourseClass>` | Sesuai |
| `getClassById(long id)` | `long id` | `CourseClass` | Sesuai |
| `addClass(CourseClass courseClass)` | `CourseClass` | `void` | Sesuai (mengisi `id` otomatis jika `<= 0`) |
| `updateClass(CourseClass updated)` | `CourseClass` | `boolean` | Sesuai |
| `deleteClass(long id)` | `long id` | `boolean` | Sesuai |

#### B. Entitas Tugas (`Assignment`) — §2.2
| Metode di `InMemoryRepository.java` | Parameter | Return Type | Status Audit |
|---|---|---|---|
| `getAllAssignments()` | `-` | `List<Assignment>` | Sesuai |
| `getAssignmentById(long id)` | `long id` | `Assignment` | Sesuai |
| `addAssignment(Assignment assignment)` | `Assignment` | `void` | Sesuai (mengisi `id` otomatis jika `<= 0`) |
| `updateAssignment(Assignment updated)` | `Assignment` | `boolean` | Sesuai |
| `deleteAssignment(long id)` | `long id` | `boolean` | Sesuai |
| `setAssignmentCompleted(long id, boolean isCompleted)` | `long, boolean` | `boolean` | Sesuai (BR-3) |

#### C. Entitas Ujian (`Exam`) — §2.3
| Metode di `InMemoryRepository.java` | Parameter | Return Type | Status Audit |
|---|---|---|---|
| `getAllExams()` | `-` | `List<Exam>` | Sesuai |
| `getExamById(long id)` | `long id` | `Exam` | Sesuai |
| `addExam(Exam exam)` | `Exam` | `void` | Sesuai (mengisi `id` otomatis jika `<= 0`) |
| `updateExam(Exam updated)` | `Exam` | `boolean` | Sesuai |
| `deleteExam(long id)` | `long id` | `boolean` | Sesuai |
| `setExamCompleted(long id, boolean isCompleted)` | `long, boolean` | `boolean` | Sesuai (BR-5) |

#### D. Entitas Pekerjaan Lain (`WorkTask`) — §2.4
| Metode di `InMemoryRepository.java` | Parameter | Return Type | Status Audit |
|---|---|---|---|
| `getAllTasks()` | `-` | `List<WorkTask>` | Sesuai |
| `getTaskById(long id)` | `long id` | `WorkTask` | Sesuai |
| `addTask(WorkTask task)` | `WorkTask` | `void` | Sesuai (mengisi `id` otomatis jika `<= 0`) |
| `updateTask(WorkTask updated)` | `WorkTask` | `boolean` | Sesuai |
| `deleteTask(long id)` | `long id` | `boolean` | Sesuai |
| `setTaskCompleted(long id, boolean isCompleted)` | `long, boolean` | `boolean` | Sesuai |

#### E. Agregasi Ringkasan (`OverviewItem`) — §2.5
| Metode di `InMemoryRepository.java` | Parameter | Return Type | Status Audit |
|---|---|---|---|
| `getAllOverviewItems()` | `-` | `List<OverviewItem>` | Sesuai (menggabungkan `Assignment`, `Exam`, dan `WorkTask`) |

#### F. Metode Tambahan (Helper Testing di `InMemoryRepository.java`)
| Metode | Parameter | Return Type | Keterangan |
|---|---|---|---|
| `clearAll()` | `-` | `void` | Menghapus seluruh data di memori (digunakan untuk unit test). |
| `resetToSampleData()` | `-` | `void` | Mengulang counter ID ke `1` dan mengisi ulang 4 data contoh per entitas. |

---

## 2. Audit Field Model Data (`model/`)

Audit dilakukan terhadap seluruh file di `app/src/main/java/com/example/myapplication/model/` serta kesesuaiannya dengan PRD Bagian 6.1 dan `DateFormatUtils.java` / `ValidationUtils.java`.

### 2.1 `CourseClass.java`
| Field Java | Tipe Java | Wajib di UI (`ValidationUtils`) | Format / Catatan |
|---|---|---|---|
| `id` | `long` | Otomatis | Primary key unik (`> 0` setelah disimpan) |
| `name` | `String` | Ya (`isNonEmpty`) | Nama mata kuliah |
| `days` | `String` | Opsional/Teks | Hari kuliah (contoh: `"Senin, Kamis"`) |
| `startTime` | `String` | Ya (`isTimeAfter`) | Format `"HH:mm"` (contoh: `"08:00"`) |
| `endTime` | `String` | Ya (`isTimeAfter`) | Format `"HH:mm"` (contoh: `"09:40"`) |
| `room` | `String` | Opsional | Ruang kelas |
| `section` | `String` | Opsional | Seksi/kelas (contoh: `"RA"`) |
| `professor` | `String` | Opsional | Nama dosen |

### 2.2 `Assignment.java`
| Field Java | Tipe Java | Wajib di UI (`ValidationUtils`) | Format / Catatan |
|---|---|---|---|
| `id` | `long` | Otomatis | Primary key unik |
| `name` | `String` | Ya (`isNonEmpty`) | Nama tugas |
| `dueDateTime` | `String` | Ya (`isDateTimeComplete`) | Format ISO `"yyyy-MM-dd HH:mm"` (contoh: `"2026-11-05 23:59"`) |
| `course` | `String` | Ya (`isCourseValid`) | Nama mata kuliah (teks string, bukan FK integer) |
| `isCompleted` | `boolean` | Default `false` | Status selesai (BR-3) |

### 2.3 `Exam.java`
| Field Java | Tipe Java | Wajib di UI (`ValidationUtils`) | Format / Catatan |
|---|---|---|---|
| `id` | `long` | Otomatis | Primary key unik |
| `name` | `String` | Ya (`isNonEmpty`) | Nama ujian |
| `dateTime` | `String` | Ya (`isDateTimeComplete`) | Format ISO `"yyyy-MM-dd HH:mm"` (contoh: `"2026-11-10 08:00"`) |
| `course` | `String` | Ya (`isCourseValid`) | Nama mata kuliah (teks string) |
| `location` | `String` | Opsional | Lokasi/ruang ujian |
| `isCompleted` | `boolean` | Default `false` | Status selesai (memverifikasi BR-5 di PRD) |

### 2.4 `WorkTask.java`
| Field Java | Tipe Java | Wajib di UI (`ValidationUtils`) | Format / Catatan |
|---|---|---|---|
| `id` | `long` | Otomatis | Primary key unik |
| `name` | `String` | Ya (`isNonEmpty`) | Nama pekerjaan |
| `dueDateTime` | `String` | Ya (`isDateTimeComplete`) | Format ISO `"yyyy-MM-dd HH:mm"` (contoh: `"2026-11-03 17:00"`) |
| `course` | `String` | Ya (`isCourseValid`) | Nama mata kuliah (teks string) |
| `isCompleted` | `boolean` | Default `false` | Status selesai |

### 2.5 `OverviewItem.java`
- **Bukan tabel database tersendiri**, melainkan model wrapper *read-only* untuk menggabungkan `Assignment`, `Exam`, dan `WorkTask` pada `OverviewFragment`.
- Memiliki `enum Type { ASSIGNMENT, EXAM, TASK }` serta field: `type`, `id`, `name`, `dateTime`, `course`, `isCompleted`, `location` (`null` untuk `ASSIGNMENT` dan `TASK`).
- Factory methods: `fromAssignment(Assignment)`, `fromExam(Exam)`, `fromTask(WorkTask)`.

### 2.6 Klarifikasi Item `[BELUM TERVERIFIKASI]` di PRD Bagian 6.1
1. **Status selesai pada `Exam` (BR-5):** Terverifikasi ada di `Exam.java` (`private boolean isCompleted`) dan `InMemoryRepository.setExamCompleted(...)`.
2. **Relasi `course` pada item:** Terverifikasi berupa `String` (nama mata kuliah), bukan *foreign key* `course_id` ke tabel `classes`. Ini memungkinkan pengguna mengisi nama mata kuliah secara bebas tanpa kendala *referential integrity* jika kelas belum didaftarkan.

---

## 3. Rancangan Skema Tabel SQLite (`college_scheduler.db`)

- **Nama Database:** `college_scheduler.db`
- **Versi Database:** `1`
- **Konvensi Primary Key:** `_id` (`BaseColumns._ID`) bertipe `INTEGER PRIMARY KEY AUTOINCREMENT` agar kompatibel dengan standar Android SQLite SDK.
- **Konvensi Boolean:** Disimpan sebagai `INTEGER NOT NULL DEFAULT 0` (`0` = belum selesai / `false`, `1` = selesai / `true`).
- **Konvensi Tanggal & Jam:** Disimpan sebagai `TEXT` dalam format ISO `"yyyy-MM-dd HH:mm"` (untuk `due_date_time` / `date_time`) dan `"HH:mm"` (untuk `start_time` / `end_time`) agar pengurutan leksikografis SQL (`ORDER BY ... ASC/DESC`) langsung akurat dan kompatibel dengan `DateFormatUtils`.

### 3.1 Diagram Skema Tabel (4 Tabel Independen)

```mermaid
erDiagram
    classes {
        INTEGER _id PK "AUTOINCREMENT"
        TEXT name "NOT NULL"
        TEXT days
        TEXT start_time "HH:mm"
        TEXT end_time "HH:mm"
        TEXT room
        TEXT section
        TEXT professor
    }

    assignments {
        INTEGER _id PK "AUTOINCREMENT"
        TEXT name "NOT NULL"
        TEXT due_date_time "NOT NULL, yyyy-MM-dd HH:mm"
        TEXT course "NOT NULL"
        INTEGER is_completed "NOT NULL DEFAULT 0"
    }

    exams {
        INTEGER _id PK "AUTOINCREMENT"
        TEXT name "NOT NULL"
        TEXT date_time "NOT NULL, yyyy-MM-dd HH:mm"
        TEXT course "NOT NULL"
        TEXT location
        INTEGER is_completed "NOT NULL DEFAULT 0"
    }

    tasks {
        INTEGER _id PK "AUTOINCREMENT"
        TEXT name "NOT NULL"
        TEXT due_date_time "NOT NULL, yyyy-MM-dd HH:mm"
        TEXT course "NOT NULL"
        INTEGER is_completed "NOT NULL DEFAULT 0"
    }
```

### 3.2 Pemetaan Kolom & Constraint per Tabel

#### 1. Tabel `classes` (Model: `CourseClass`)
| Kolom SQLite | Tipe & Constraint | Pemetaan Field Java | Keterangan |
|---|---|---|---|
| `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `CourseClass.id` | ID unik kelas |
| `name` | `TEXT NOT NULL` | `CourseClass.name` | Nama mata kuliah |
| `days` | `TEXT` | `CourseClass.days` | Hari kuliah |
| `start_time` | `TEXT` | `CourseClass.startTime` | Jam mulai (`"HH:mm"`) |
| `end_time` | `TEXT` | `CourseClass.endTime` | Jam selesai (`"HH:mm"`) |
| `room` | `TEXT` | `CourseClass.room` | Ruang kelas (opsional) |
| `section` | `TEXT` | `CourseClass.section` | Seksi (opsional) |
| `professor` | `TEXT` | `CourseClass.professor` | Nama dosen (opsional) |

```sql
CREATE TABLE classes (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    days TEXT,
    start_time TEXT,
    end_time TEXT,
    room TEXT,
    section TEXT,
    professor TEXT
);
```

#### 2. Tabel `assignments` (Model: `Assignment`)
| Kolom SQLite | Tipe & Constraint | Pemetaan Field Java | Keterangan |
|---|---|---|---|
| `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `Assignment.id` | ID unik tugas |
| `name` | `TEXT NOT NULL` | `Assignment.name` | Nama tugas |
| `due_date_time` | `TEXT NOT NULL` | `Assignment.dueDateTime` | Tenggat (`"yyyy-MM-dd HH:mm"`) |
| `course` | `TEXT NOT NULL` | `Assignment.course` | Nama mata kuliah |
| `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `Assignment.isCompleted` | `0` = belum, `1` = selesai |

```sql
CREATE TABLE assignments (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    due_date_time TEXT NOT NULL,
    course TEXT NOT NULL,
    is_completed INTEGER NOT NULL DEFAULT 0
);
```

#### 3. Tabel `exams` (Model: `Exam`)
| Kolom SQLite | Tipe & Constraint | Pemetaan Field Java | Keterangan |
|---|---|---|---|
| `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `Exam.id` | ID unik ujian |
| `name` | `TEXT NOT NULL` | `Exam.name` | Nama ujian |
| `date_time` | `TEXT NOT NULL` | `Exam.dateTime` | Jadwal ujian (`"yyyy-MM-dd HH:mm"`) |
| `course` | `TEXT NOT NULL` | `Exam.course` | Nama mata kuliah |
| `location` | `TEXT` | `Exam.location` | Lokasi ujian (opsional) |
| `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `Exam.isCompleted` | `0` = belum, `1` = selesai |

```sql
CREATE TABLE exams (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    date_time TEXT NOT NULL,
    course TEXT NOT NULL,
    location TEXT,
    is_completed INTEGER NOT NULL DEFAULT 0
);
```

#### 4. Tabel `tasks` (Model: `WorkTask`)
| Kolom SQLite | Tipe & Constraint | Pemetaan Field Java | Keterangan |
|---|---|---|---|
| `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | `WorkTask.id` | ID unik pekerjaan |
| `name` | `TEXT NOT NULL` | `WorkTask.name` | Nama pekerjaan |
| `due_date_time` | `TEXT NOT NULL` | `WorkTask.dueDateTime` | Tenggat (`"yyyy-MM-dd HH:mm"`) |
| `course` | `TEXT NOT NULL` | `WorkTask.course` | Nama mata kuliah |
| `is_completed` | `INTEGER NOT NULL DEFAULT 0` | `WorkTask.isCompleted` | `0` = belum, `1` = selesai |

```sql
CREATE TABLE tasks (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    due_date_time TEXT NOT NULL,
    course TEXT NOT NULL,
    is_completed INTEGER NOT NULL DEFAULT 0
);
```

---

## 4. Rencana Penyesuaian BR-1 PRD untuk Web Service

Pada `brief/PRD-college-scheduler.md` (Bagian 6.2, Bagian 9.2 BR-1, dan Bagian 11) serta `docs/serah-terima-backend.md` (§3.1), aplikasi awalnya ditetapkan 100% *offline-only* tanpa izin `INTERNET` maupun komunikasi server. Untuk memenuhi cakupan proyek mata kuliah pada fase akhir (**BE-08 s/d BE-09**), berikut rencana penyesuaian yang akan diterapkan ke PRD:

### 4.1 Perubahan Aturan Bisnis BR-1
- **BR-1 Sebelumnya:** Semua data disimpan lokal; tidak ada komunikasi ke server dan tidak boleh ada permission `INTERNET`.
- **BR-1 Rencana Baru (Offline-First + Web Service Sync):**
  1. **SQLite lokal tetap menjadi sumber data utama** (*single source of truth* di perangkat) sehingga seluruh fitur CRUD, pengurutan, filter, dan status selesai tetap berjalan normal tanpa koneksi internet (BE-01 s/d BE-07).
  2. **Sinkronisasi Web Service REST API** ditambahkan pada BE-08 s/d BE-09 menggunakan Retrofit + Gson dengan permission `INTERNET` dan `ACCESS_NETWORK_STATE` di `AndroidManifest.xml`.
  3. **Ketahanan Offline:** Operasi jaringan selalu berjalan di *background thread* dan memeriksa status koneksi terlebih dahulu (`NetworkUtils`). Jika perangkat offline atau server gagal dihubungi, aplikasi tidak crash dan menampilkan pesan error ramah berbahasa Indonesia dari `res/values/strings.xml`.

### 4.2 Rencana Endpoint Web Service (BE-08 & BE-09)
| Entitas | Endpoint REST | Operasi |
|---|---|---|
| `CourseClass` | `GET /classes`, `POST /classes`, `PUT /classes/{id}`, `DELETE /classes/{id}` | Sinkronisasi daftar kelas |
| `Assignment` | `GET /assignments`, `POST /assignments`, `PUT /assignments/{id}`, `DELETE /assignments/{id}` | Sinkronisasi tugas & status selesai |
| `Exam` | `GET /exams`, `POST /exams`, `PUT /exams/{id}`, `DELETE /exams/{id}` | Sinkronisasi ujian & status selesai |
| `WorkTask` | `GET /tasks`, `POST /tasks`, `PUT /tasks/{id}`, `DELETE /tasks/{id}` | Sinkronisasi pekerjaan lain & status selesai |

### 4.3 Bagian PRD yang Perlu Diperbarui (pada BE-08 / BE-10)
1. **PRD Bagian 6.2 (Batasan Versi Ini):** Menghapus/merevisi larangan "tidak ada komunikasi server" khusus untuk sinkronisasi REST API opsional.
2. **PRD Bagian 9.2 (BR-1):** Memperbarui definisi BR-1 dari *Offline-Only* menjadi *Offline-First dengan Sinkronisasi Web Service*.
3. **PRD Bagian 10 & 11 (Teknologi & Tools):** Mengisi status penyimpanan lokal menjadi `SQLite (SQLiteOpenHelper)` dan menambahkan layer jaringan `Retrofit + Gson`.
4. **PRD Bagian 15 (Riwayat Dokumen):** Mencatat pembaruan versi PRD terkait integrasi SQLite dan Web Service.
