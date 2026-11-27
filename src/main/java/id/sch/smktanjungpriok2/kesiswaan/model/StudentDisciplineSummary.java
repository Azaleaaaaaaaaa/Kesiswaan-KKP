package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;

/**
 * Data Transfer Object (DTO) untuk rekapitulasi poin pelanggaran dan status sanksi siswa.
 */
public class StudentDisciplineSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    private int studentId;
    private String nis;
    private String studentName;
    private int classId;
    private String className;
    private int totalViolations;
    private int totalPoints;
    private SanctionLevel sanctionLevel;
    private String lastIncidentDate;
    private int unhandledViolations;

    public StudentDisciplineSummary() {
        this.sanctionLevel = SanctionLevel.AMAN;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getTotalViolations() {
        return totalViolations;
    }

    public void setTotalViolations(int totalViolations) {
        this.totalViolations = totalViolations;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public SanctionLevel getSanctionLevel() {
        return sanctionLevel;
    }

    public void setSanctionLevel(SanctionLevel sanctionLevel) {
        this.sanctionLevel = sanctionLevel != null ? sanctionLevel : SanctionLevel.AMAN;
    }

    public String getLastIncidentDate() {
        return lastIncidentDate;
    }

    public void setLastIncidentDate(String lastIncidentDate) {
        this.lastIncidentDate = lastIncidentDate;
    }

    public int getUnhandledViolations() {
        return unhandledViolations;
    }

    public void setUnhandledViolations(int unhandledViolations) {
        this.unhandledViolations = unhandledViolations;
    }

    public boolean isAllResolved() {
        return totalViolations > 0 && unhandledViolations == 0;
    }
}
