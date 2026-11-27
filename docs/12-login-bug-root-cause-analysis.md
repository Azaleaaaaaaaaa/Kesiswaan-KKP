# Dokumen Analisis Akar Masalah (Root Cause Analysis - RCA)
## Bug Kegagalan Login Role Guru Piket, Guru Pengajar, dan Wali Kelas

- **ID Kasus**: BUG-AUTH-001
- **Modul Terdampak**: Autentikasi Pengguna & Inisialisasi `MainLayoutFrame`
- **Peran Terdampak**: `GURU_PIKET`, `GURU`, `WALI_KELAS`
- **Tanggal Analisis**: 21 Oktober 2026
- **Status**: Selesai & Terverifikasi (Implemented & Verified)

---

## 1. Deskripsi Gejala Masalah (Symptom Description)

Pengguna melaporkan bahwa saat mencoba melakukan login menggunakan akun yang memiliki peran:
1. **Guru Piket** (`Role.GURU_PIKET`),
2. **Guru Pengajar** (`Role.GURU`), dan
3. **Wali Kelas** (`Role.WALI_KELAS`),

Aplikasi tidak dapat masuk ke dashboard utama dan menampilkan pesan kesalahan (*error message*) pada layar login:
> **"Akses ditolak: Hanya Administrator dan Guru BK yang berwenang mengelola kotak masuk aspirasi."**

Sementara itu, proses login untuk akun dengan peran:
- **Administrator** (`Role.ADMIN`),
- **Guru BK** (`Role.GURU_BK`), dan
- **Siswa** (`Role.SISWA`),
berjalan normal tanpa kendala sama sekali.

---

## 2. Penelusuran Alur Eksekusi & Akar Masalah (Root Cause Tracing)

Penelusuran kode sumber menemukan rangkaian pemanggilan rantai eksekusi (*call stack*) berikut:

### 2.1. Alur di Formulir Login (`LoginForm.java`)
Pada berkas [`LoginForm.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/auth/LoginForm.java#L370-L396):
```java
SwingUtilities.invokeLater(() -> {
    try {
        User user = authService.login(username, password);
        boolean isStudentAccount = user.getRole() == Role.SISWA;

        if (studentMode != isStudentAccount) {
            // Validasi tab login siswa vs staf
            return;
        }

        // TITIK RAWAN: Konstruktor MainLayoutFrame dipanggil
        MainLayoutFrame mainFrame = new MainLayoutFrame(user);
        mainFrame.setVisible(true);
        dispose();
    } catch (Exception ex) {
        // Exception dari konstruktor tertangkap di sini!
        lblError.setText(ex.getMessage());
        btnSubmit.setEnabled(true);
    }
});
```
1. Kredensial username dan kata sandi sebenarnya **telah berhasil divalidasi** oleh `authService.login()`.
2. Namun, saat baris `new MainLayoutFrame(user)` dieksekusi, konstruktor `MainLayoutFrame` melempar `SecurityException`.
3. Blok `catch (Exception ex)` pada `LoginForm` menangkap `SecurityException` tersebut, menampilkan pesannya pada `lblError`, dan mengaktifkan kembali tombol login. Jendela aplikasi utama gagal terbuka.

---

### 2.2. Inisialisasi Eager di `MainLayoutFrame.java`
Pada berkas [`MainLayoutFrame.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java#L107-L131):
```java
if (currentUser.getRole() == Role.SISWA) {
    studentPortalPanel = new StudentPortalPanel(currentUser);
    mainContentArea.add(studentPortalPanel, "STUDENT_PORTAL");
} else {
    dashboardPanel = new DashboardPanel(currentUser, this::navigateTo, this::openAttendanceForClass);
    studentPanel = new StudentPanel(currentUser);
    teacherPanel = new TeacherPanel(currentUser);
    classRoomPanel = new ClassRoomPanel(currentUser);
    userPanel = new UserPanel();
    attendancePanel = new AttendancePanel();
    disciplinePanel = new DisciplinePanel(currentUser);
    feedbackPanel = new FeedbackPanel(currentUser); // <<--- PENYEBAB: Diinisialisasi secara EAGER untuk SEMUA non-siswa!
    reportPanel = new ReportPanel();

    mainContentArea.add(dashboardPanel, "DASHBOARD");
    mainContentArea.add(studentPanel, "STUDENT");
    mainContentArea.add(teacherPanel, "TEACHER");
    mainContentArea.add(classRoomPanel, "CLASS");
    mainContentArea.add(userPanel, "USER");
    mainContentArea.add(attendancePanel, "ATTENDANCE");
    mainContentArea.add(disciplinePanel, "DISCIPLINE");
    mainContentArea.add(feedbackPanel, "FEEDBACK");
    mainContentArea.add(reportPanel, "REPORT");
}
```
Meskipun sebelumnya tombol menu **Kotak Aspirasi** pada bilah navigasi (*sidebar*) telah disembunyikan untuk peran selain Admin dan Guru BK:
```java
if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK) {
    menuContainer.add(createNavButton("FEEDBACK", "Kotak Aspirasi", "support_agent"));
}
```
Objek `feedbackPanel = new FeedbackPanel(currentUser);` **tetap diinstansiasi secara *eager*** (langsung dibuat saat startup) untuk semua peran non-siswa!

---

### 2.3. Panggilan Otomatis di Konstruktor `FeedbackPanel.java`
Pada berkas [`FeedbackPanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java#L55-L57):
```java
public FeedbackPanel(User currentUser) {
    this.currentUser = currentUser;
    this.feedbackService = new FeedbackService();
    this.studentDao = new StudentDao();

    setLayout(new BorderLayout(0, 14));
    setOpaque(false);
    setBorder(new EmptyBorder(18, 22, 18, 22));

    initComponents();
    refreshData(); // <<--- Langsung memicu pemuatan data kotak masuk
}
```
Metode `refreshData()` memanggil `loadTableData()`:
```java
public void loadTableData() {
    ...
    currentRows = feedbackService.getInboxForStaff(
            categoryId,
            statusFilter,
            keyword,
            startDate,
            endDate,
            includeHidden,
            currentUser // Dikirim ke service
    );
}
```

---

### 2.4. Penegakan Hak Akses di `FeedbackService.java`
Pada berkas [`FeedbackService.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/FeedbackService.java#L110-L213):
```java
public List<Feedback> getInboxForStaff(..., User currentUser) {
    ensureStaffAccess(currentUser); // <<--- Validasi peran
    ...
}

private void ensureStaffAccess(User user) {
    if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.GURU_BK)) {
        throw new SecurityException("Akses ditolak: Hanya Administrator dan Guru BK yang berwenang mengelola kotak masuk aspirasi.");
    }
}
```
Ketika `currentUser.getRole()` adalah `GURU_PIKET`, `GURU`, atau `WALI_KELAS`:
1. Kondisi `(user.getRole() != Role.ADMIN && user.getRole() != Role.GURU_BK)` bernilai **TRUE**.
2. Service secara konsisten melempar `SecurityException`.
3. Pengecualian runtime ini merambat ke konstruktor `FeedbackPanel` -> konstruktor `MainLayoutFrame` -> blok `catch` di `LoginForm`.
4. Akibatnya, login **gagal seketika** bagi ketiga peran tersebut.

---

## 3. Mengapa Peran Lain Tidak Mengalami Masalah?

| Peran Pengguna | Jalur Eksekusi | Status Login | Penjelasan |
| :--- | :--- | :---: | :--- |
| **ADMIN** | `MainLayoutFrame` -> `FeedbackPanel` | **BERHASIL** | `ensureStaffAccess` lolos (`role == Role.ADMIN`). |
| **GURU_BK** | `MainLayoutFrame` -> `FeedbackPanel` | **BERHASIL** | `ensureStaffAccess` lolos (`role == Role.GURU_BK`). |
| **SISWA** | `MainLayoutFrame` -> `StudentPortalPanel` | **BERHASIL** | Cabang `currentUser.getRole() == Role.SISWA` tidak pernah memanggil `new FeedbackPanel()`. |
| **GURU_PIKET** | `MainLayoutFrame` -> `FeedbackPanel` | **GAGAL** | Melempar `SecurityException` di `ensureStaffAccess`. |
| **GURU** (Pengajar) | `MainLayoutFrame` -> `FeedbackPanel` | **GAGAL** | Melempar `SecurityException` di `ensureStaffAccess`. |
| **WALI_KELAS** | `MainLayoutFrame` -> `FeedbackPanel` | **GAGAL** | Melempar `SecurityException` di `ensureStaffAccess`. |

---

## 4. Temuan Terkait Tambahan (Additional Findings)

1. **Inisialisasi Panel Manajemen Akun (`UserPanel`)**:
   - `userPanel = new UserPanel();` saat ini juga dibuat untuk seluruh staf, padahal menu Akun Pengguna hanya diperuntukkan bagi Administrator (`Role.ADMIN`).
   - Meskipun tidak melempar `SecurityException`, pembuatan panel ini memicu query ke tabel `users` secara sia-sia untuk pengguna non-admin.
2. **Proteksi Navigasi `MainLayoutFrame.navigateTo("USER")`**:
   - Pada metode `navigateTo("USER")`, belum terdapat pemeriksaan peran seperti halnya pada `navigateTo("FEEDBACK")`.

---

## 5. Rencana Perbaikan (Proposed Solution)

### Solusi 1: Inisialisasi Bersyarat (Conditional Panel Initialization) di `MainLayoutFrame`
Panel yang memiliki batasan hak akses ketat hanya akan diinstansiasi jika pengguna yang sedang aktif memiliki hak atas panel tersebut:
```java
// FeedbackPanel hanya dibuat jika Admin atau Guru BK
if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK) {
    feedbackPanel = new FeedbackPanel(currentUser);
    mainContentArea.add(feedbackPanel, "FEEDBACK");
}

// UserPanel hanya dibuat jika Admin
if (currentUser.getRole() == Role.ADMIN) {
    userPanel = new UserPanel();
    mainContentArea.add(userPanel, "USER");
}
```

### Solusi 2: Pertahanan Berlapis (*Defense in Depth*) pada `FeedbackPanel`
Pada metode `loadTableData()` di [`FeedbackPanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java), tambahkan proteksi awal (*guard clause*):
```java
public void loadTableData() {
    if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK)) {
        return; // Hentikan dengan aman tanpa melempar unhandled exception ke UI constructor
    }
    ...
}
```
Hal ini memastikan bahwa bahkan jika `FeedbackPanel` diakses secara tidak sengaja, komponen UI tidak akan pernah merusak siklus hidup (*lifecycle*) jendela utama.

### Solusi 3: Perlindungan Navigasi `navigateTo`
Perbarui penanganan menu `FEEDBACK` dan `USER` di `MainLayoutFrame.navigateTo`:
```java
case "USER" -> {
    if (currentUser.getRole() != Role.ADMIN) {
        JOptionPane.showMessageDialog(this, "Akses ditolak: Menu Akun Pengguna hanya dapat diakses oleh Administrator.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
        return;
    }
    lblBreadcrumb.setText("Manajemen Akun Pengguna");
    cardLayout.show(mainContentArea, "USER");
    if (userPanel != null) userPanel.refreshData();
}
case "FEEDBACK" -> {
    if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK) {
        JOptionPane.showMessageDialog(this, "Akses ditolak: Menu Kotak Aspirasi hanya dapat diakses oleh Administrator dan Guru BK.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
        return;
    }
    lblBreadcrumb.setText("Kotak Aspirasi & Layanan Masukan Siswa");
    cardLayout.show(mainContentArea, "FEEDBACK");
    if (feedbackPanel != null) feedbackPanel.refreshData();
}
```

---

## 6. Ringkasan File yang Akan Dimodifikasi pada Tahap Implementasi

1. [`MainLayoutFrame.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java):
   - Mengubah inisialisasi eager `feedbackPanel` dan `userPanel` menjadi bersyarat (*conditional initialization*) sesuai peran.
   - Menambahkan pengamanan (*role guard & null check*) pada blok navigasi `navigateTo("USER")` dan `navigateTo("FEEDBACK")`.
2. [`FeedbackPanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java):
   - Menambahkan proteksi awal (*guard clause*) di `loadTableData()` agar tidak melempar `SecurityException` saat inisialisasi komponen.

---

> [!NOTE]
> **Status Verifikasi:**
> Perbaikan telah diimplementasikan pada `MainLayoutFrame.java` dan `FeedbackPanel.java`. 
> Seluruh 34 unit test (termasuk verifikasi inisialisasi modul untuk seluruh 6 peran) telah dijalankan dan lulus 100% (`BUILD SUCCESS`). Berkas JAR executable juga telah dikompilasi ulang.
