package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Tingkat keparahan pelanggaran tata tertib sekolah.
 */
public enum SeverityLevel {
    RINGAN("Ringan", "#0D9488", "#E6FFFA"),
    SEDANG("Sedang", "#D97706", "#FEF3C7"),
    BERAT("Berat", "#DC2626", "#FEE2E2");

    private final String displayName;
    private final String hexColor;
    private final String bgHexColor;

    SeverityLevel(String displayName, String hexColor, String bgHexColor) {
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

    public static SeverityLevel fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return RINGAN;
        }
        for (SeverityLevel s : values()) {
            if (s.name().equalsIgnoreCase(text) || s.displayName.equalsIgnoreCase(text)) {
                return s;
            }
        }
        return RINGAN;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
