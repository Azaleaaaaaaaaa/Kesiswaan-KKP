package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Status kehadiran harian siswa. Nilai {@link #name()} identik dengan
 * CHECK constraint kolom attendances.status di schema.sql.
 */
public enum AttendanceStatus {
    BELUM_INPUT("Belum Input", "-"),
    HADIR("Hadir", "H"),
    SAKIT("Sakit", "S"),
    IZIN("Izin", "I"),
    ALPA("Alpa", "A");

    private final String label;
    private final String code;

    AttendanceStatus(String label, String code) {
        this.label = label;
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    /** Kode singkat satu huruf untuk tabel rekap (H/S/I/A atau - untuk belum input). */
    public String getCode() {
        return code;
    }

    /** True jika status merupakan status kehadiran definitif (bukan BELUM_INPUT). */
    public boolean isRecorded() {
        return this != BELUM_INPUT;
    }

    public static AttendanceStatus fromString(String value) {
        if (value == null || value.isBlank() || value.equalsIgnoreCase("BELUM_INPUT") || value.equals("-")) {
            return BELUM_INPUT;
        }
        return AttendanceStatus.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}
