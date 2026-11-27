package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Status penanganan aspirasi / masukan siswa (FDB-04).
 */
public enum FeedbackStatus {
    BARU("Baru Masuk", "#3B82F6", "#EFF6FF"),
    DIBACA("Sudah Dibaca", "#6366F1", "#EEF2FF"),
    DIPROSES("Dalam Proses", "#D97706", "#FEF3C7"),
    SELESAI("Selesai Ditanggapi", "#10B981", "#D1FAE5");

    private final String displayName;
    private final String hexColor;
    private final String bgHexColor;

    FeedbackStatus(String displayName, String hexColor, String bgHexColor) {
        this.displayName = displayName;
        this.hexColor = hexColor;
        this.bgHexColor = bgHexColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getHexColor() {
        return hexColor;
    }

    public String getBgHexColor() {
        return bgHexColor;
    }

    public static FeedbackStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BARU;
        }
        for (FeedbackStatus s : values()) {
            if (s.name().equalsIgnoreCase(text.trim()) || s.displayName.equalsIgnoreCase(text.trim())) {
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
