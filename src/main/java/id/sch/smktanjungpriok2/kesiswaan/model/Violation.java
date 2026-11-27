package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entitas transaksi kejadian pelanggaran tata tertib oleh siswa.
 */
public class Violation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private String studentNis;
    private String studentName;
    private String className;
    private int violationTypeId;
    private String violationName;
    private int points;
    private SeverityLevel severityLevel;
    private Integer reportedByTeacherId;
    private Integer reportedByUserId;
    private String reporterName;
    private int academicYearId;
    private String academicYearName;
    private String incidentDate;
    private String incidentTime;
    private String evidencePhotoPath;
    private String description;
    private String createdAt;
    private SanctionStatus sanctionStatus;

    public Violation() {
        this.severityLevel = SeverityLevel.RINGAN;
        this.sanctionStatus = SanctionStatus.PROSES;
        this.incidentTime = "07:00";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentNis() {
        return studentNis;
    }

    public void setStudentNis(String studentNis) {
        this.studentNis = studentNis;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getViolationTypeId() {
        return violationTypeId;
    }

    public void setViolationTypeId(int violationTypeId) {
        this.violationTypeId = violationTypeId;
    }

    public String getViolationName() {
        return violationName;
    }

    public void setViolationName(String violationName) {
        this.violationName = violationName;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public SeverityLevel getSeverityLevel() {
        return severityLevel;
    }

    public void setSeverityLevel(SeverityLevel severityLevel) {
        this.severityLevel = severityLevel != null ? severityLevel : SeverityLevel.RINGAN;
    }

    public Integer getReportedByTeacherId() {
        return reportedByTeacherId;
    }

    public void setReportedByTeacherId(Integer reportedByTeacherId) {
        this.reportedByTeacherId = reportedByTeacherId;
    }

    public Integer getReportedByUserId() {
        return reportedByUserId;
    }

    public void setReportedByUserId(Integer reportedByUserId) {
        this.reportedByUserId = reportedByUserId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public int getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(int academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public String getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(String incidentDate) {
        this.incidentDate = incidentDate;
    }

    public String getIncidentTime() {
        return incidentTime;
    }

    public void setIncidentTime(String incidentTime) {
        this.incidentTime = incidentTime;
    }

    public String getEvidencePhotoPath() {
        return evidencePhotoPath;
    }

    public void setEvidencePhotoPath(String evidencePhotoPath) {
        this.evidencePhotoPath = evidencePhotoPath;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public SanctionStatus getSanctionStatus() {
        return sanctionStatus;
    }

    public void setSanctionStatus(SanctionStatus sanctionStatus) {
        this.sanctionStatus = sanctionStatus != null ? sanctionStatus : SanctionStatus.PROSES;
    }

    public boolean hasEvidencePhoto() {
        return evidencePhotoPath != null && !evidencePhotoPath.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Violation violation = (Violation) o;
        return id == violation.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
