package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Status sesi bimbingan konseling privat BK.
 */
public enum CounselingStatus {
    BARU("Kasus Baru", "#3B82F6"),
    PROSES("Dalam Pendampingan", "#D97706"),
    SELESAI("Kasus Terselesaikan", "#10B981");

    private final String displayName;
    private final String hexColor;

    CounselingStatus(String displayName, String hexColor) {
        this.displayName = displayName;
        this.hexColor = hexColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getHexColor() {
        return hexColor;
    }

    public static CounselingStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BARU;
        }
        for (CounselingStatus s : values()) {
            if (s.name().equalsIgnoreCase(text) || s.displayName.equalsIgnoreCase(text)) {
                return s;
            }
        }
        return BARU;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
