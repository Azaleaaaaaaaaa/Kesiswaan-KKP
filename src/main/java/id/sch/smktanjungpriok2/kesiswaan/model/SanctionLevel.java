package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Tingkatan sanksi berdasarkan akumulasi poin pelanggaran siswa.
 */
public enum SanctionLevel {
    AMAN("Aman / Pembinaan Rutin", 0, 29, "#10B981", "#D1FAE5"),
    PERINGATAN_SP1("Surat Peringatan 1 (SP 1)", 30, 59, "#F59E0B", "#FEF3C7"),
    PERINGATAN_SP2("Surat Peringatan 2 (SP 2)", 60, 99, "#EA580C", "#FFEDD5"),
    PANGGILAN_ORANG_TUA("SP 3 / Panggilan Orang Tua", 100, Integer.MAX_VALUE, "#DC2626", "#FEE2E2");

    private final String displayName;
    private final int minPoints;
    private final int maxPoints;
    private final String hexColor;
    private final String bgHexColor;

    SanctionLevel(String displayName, int minPoints, int maxPoints, String hexColor, String bgHexColor) {
        this.displayName = displayName;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
        this.hexColor = hexColor;
        this.bgHexColor = bgHexColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinPoints() {
        return minPoints;
    }

    public int getMaxPoints() {
        return maxPoints;
    }

    public String getHexColor() {
        return hexColor;
    }

    public String getBgHexColor() {
        return bgHexColor;
    }

    public static SanctionLevel fromPoints(int points, int sp1Threshold, int sp2Threshold, int sp3Threshold) {
        if (points >= sp3Threshold) {
            return PANGGILAN_ORANG_TUA;
        } else if (points >= sp2Threshold) {
            return PERINGATAN_SP2;
        } else if (points >= sp1Threshold) {
            return PERINGATAN_SP1;
        }
        return AMAN;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
