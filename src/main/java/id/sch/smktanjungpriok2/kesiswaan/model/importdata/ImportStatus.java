package id.sch.smktanjungpriok2.kesiswaan.model.importdata;

/**
 * Status validasi baris saat proses pratinjau import data Excel.
 */
public enum ImportStatus {
    VALID("Siap Simpan"),
    DUPLICATE("Duplikat (Sudah Terdaftar)"),
    ERROR("Bermasalah / Tidak Lengkap");

    private final String displayLabel;

    ImportStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
