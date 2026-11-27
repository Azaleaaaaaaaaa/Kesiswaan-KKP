package id.sch.smktanjungpriok2.kesiswaan.model;

public enum Role {
    ADMIN("Administrator"),
    KEPALA_SEKOLAH("Kepala Sekolah"),
    GURU("Guru Pengajar"),
    GURU_PIKET("Guru Piket"),
    WALI_KELAS("Wali Kelas"),
    GURU_BK("Guru BK"),
    SISWA("Siswa");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String roleStr) {
        if (roleStr == null) return null;
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(roleStr.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Peran pengguna tidak valid: " + roleStr);
    }
}
