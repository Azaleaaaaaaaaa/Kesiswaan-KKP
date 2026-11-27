package id.sch.smktanjungpriok2.kesiswaan.model;

import java.time.LocalDate;

/**
 * Satu baris lembar presensi: status kehadiran satu siswa (via enrollment) pada satu tanggal.
 * Atribut studentNis/studentName/gender hanya untuk keperluan tampilan.
 */
public class Attendance {
    private Integer id;              // null jika belum pernah disimpan
    private int enrollmentId;
    private int studentId;
    private String studentNis;
    private String studentName;
    private String gender;
    private LocalDate attendanceDate;
    private AttendanceStatus status = AttendanceStatus.BELUM_INPUT;
    private String notes;
    private String updatedAt;
    private String updatedByName;

    public Attendance() {
    }

    /** True jika baris ini sudah tersimpan di basis data. */
    public boolean isSaved() {
        return id != null;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentNis() {
        return studentNis;
    }

    public void setStudentNis(String studentNis) {
        this.studentNis = studentNis;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status != null ? status : AttendanceStatus.HADIR;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }
}
