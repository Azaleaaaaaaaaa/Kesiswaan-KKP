package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Rekapitulasi kehadiran satu siswa dalam satu periode (misal: satu bulan).
 */
public class AttendanceSummary {
    private int studentId;
    private String studentNis;
    private String studentName;
    private int hadir;
    private int sakit;
    private int izin;
    private int alpa;
    private boolean alpaWarning;

    public AttendanceSummary() {
    }

    /** Jumlah hari yang sudah tercatat presensinya. */
    public int getTotalRecorded() {
        return hadir + sakit + izin + alpa;
    }

    /** Persentase kehadiran (Hadir / total tercatat). 0 jika belum ada catatan. */
    public double getAttendancePercentage() {
        int total = getTotalRecorded();
        return total == 0 ? 0.0 : (hadir * 100.0) / total;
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

    public int getHadir() {
        return hadir;
    }

    public void setHadir(int hadir) {
        this.hadir = hadir;
    }

    public int getSakit() {
        return sakit;
    }

    public void setSakit(int sakit) {
        this.sakit = sakit;
    }

    public int getIzin() {
        return izin;
    }

    public void setIzin(int izin) {
        this.izin = izin;
    }

    public int getAlpa() {
        return alpa;
    }

    public void setAlpa(int alpa) {
        this.alpa = alpa;
    }

    public boolean isAlpaWarning() {
        return alpaWarning;
    }

    public void setAlpaWarning(boolean alpaWarning) {
        this.alpaWarning = alpaWarning;
    }
}
