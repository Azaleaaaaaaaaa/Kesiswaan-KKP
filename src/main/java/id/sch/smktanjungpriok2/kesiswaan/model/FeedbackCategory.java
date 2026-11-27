package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Model entitas kategori aspirasi/masukan siswa (tabel feedback_categories).
 */
public class FeedbackCategory {

    private int id;
    private String name;
    private Role defaultTargetRole;

    public FeedbackCategory() {
    }

    public FeedbackCategory(int id, String name, Role defaultTargetRole) {
        this.id = id;
        this.name = name;
        this.defaultTargetRole = defaultTargetRole;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Role getDefaultTargetRole() {
        return defaultTargetRole;
    }

    public void setDefaultTargetRole(Role defaultTargetRole) {
        this.defaultTargetRole = defaultTargetRole;
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
