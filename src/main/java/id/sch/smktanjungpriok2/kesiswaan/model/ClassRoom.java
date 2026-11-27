package id.sch.smktanjungpriok2.kesiswaan.model;

public class ClassRoom {
    private int id;
    private int departmentId;
    private Integer homeroomTeacherId;
    private String gradeLevel; // X, XI, XII
    private String className;

    // Relasi untuk kemudahan tampilan di tabel / dropdown
    private String departmentCode;
    private String departmentName;
    private String homeroomTeacherName;

    public ClassRoom() {
    }

    public ClassRoom(int id, int departmentId, Integer homeroomTeacherId, String gradeLevel, String className) {
        this.id = id;
        this.departmentId = departmentId;
        this.homeroomTeacherId = homeroomTeacherId;
        this.gradeLevel = gradeLevel;
        this.className = className;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getHomeroomTeacherId() {
        return homeroomTeacherId;
    }

    public void setHomeroomTeacherId(Integer homeroomTeacherId) {
        this.homeroomTeacherId = homeroomTeacherId;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getHomeroomTeacherName() {
        return homeroomTeacherName;
    }

    public void setHomeroomTeacherName(String homeroomTeacherName) {
        this.homeroomTeacherName = homeroomTeacherName;
    }

    @Override
    public String toString() {
        return className;
    }
}
