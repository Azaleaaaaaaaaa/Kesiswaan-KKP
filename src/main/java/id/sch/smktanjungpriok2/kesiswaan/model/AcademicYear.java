package id.sch.smktanjungpriok2.kesiswaan.model;

public class AcademicYear {
    private int id;
    private String yearName;
    private String semester; // GANJIL, GENAP
    private boolean active;

    public AcademicYear() {
    }

    public AcademicYear(int id, String yearName, String semester, boolean active) {
        this.id = id;
        this.yearName = yearName;
        this.semester = semester;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getYearName() {
        return yearName;
    }

    public void setYearName(String yearName) {
        this.yearName = yearName;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDisplayName() {
        return (yearName != null ? yearName : "") + (semester != null ? " " + semester : "");
    }

    @Override
    public String toString() {
        return "T.A. " + yearName + " (" + semester + ")";
    }
}
