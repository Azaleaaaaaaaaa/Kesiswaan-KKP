package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Status penyelesaian sanksi atau tindakan pembinaan pelanggaran.
 */
public enum SanctionStatus {
    PROSES("Dalam Proses", "#D97706"),
    SELESAI("Selesai / Tuntas", "#10B981");

    private final String displayName;
    private final String hexColor;

    SanctionStatus(String displayName, String hexColor) {
        this.displayName = displayName;
        this.hexColor = hexColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getHexColor() {
        return hexColor;
    }

    public static SanctionStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return PROSES;
        }
        for (SanctionStatus s : values()) {
            if (s.name().equalsIgnoreCase(text) || s.displayName.equalsIgnoreCase(text)) {
                return s;
            }
        }
        return PROSES;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
