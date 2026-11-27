package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;

/**
 * Model data transfer object (DTO) untuk baris Laporan Detail Kasus Bimbingan Konseling & Pelanggaran Siswa (LAP-05B).
 */
public class CounselingDetailItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String eventDate;
    private String studentNis;
    private String studentName;
    private String className;
    private String violationCategory;
    private String violationName;
    private int points;
    private String counselorOrReporter;
    private String status;
    private String sourceType; // "KONSELING" atau "PELANGGARAN"

    public CounselingDetailItem() {
    }

    public CounselingDetailItem(int id, String eventDate, String studentNis, String studentName,
                                String className, String violationCategory, String violationName,
                                int points, String counselorOrReporter, String status, String sourceType) {
        this.id = id;
        this.eventDate = eventDate;
        this.studentNis = studentNis;
        this.studentName = studentName;
        this.className = className;
        this.violationCategory = violationCategory;
        this.violationName = violationName;
        this.points = points;
        this.counselorOrReporter = counselorOrReporter;
        this.status = status;
        this.sourceType = sourceType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEventDate() {
        return eventDate != null ? eventDate : "-";
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getStudentNis() {
        return studentNis != null ? studentNis : "-";
    }

    public void setStudentNis(String studentNis) {
        this.studentNis = studentNis;
    }

    public String getStudentName() {
        return studentName != null ? studentName : "-";
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className != null ? className : "-";
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getViolationCategory() {
        return violationCategory != null ? violationCategory : "-";
    }

    public void setViolationCategory(String violationCategory) {
        this.violationCategory = violationCategory;
    }

    public String getViolationName() {
        return violationName != null ? violationName : "-";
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

    public String getCounselorOrReporter() {
        return counselorOrReporter != null ? counselorOrReporter : "-";
    }

    public void setCounselorOrReporter(String counselorOrReporter) {
        this.counselorOrReporter = counselorOrReporter;
    }

    public String getStatus() {
        return status != null ? status : "BARU";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSourceType() {
        return sourceType != null ? sourceType : "KONSELING";
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}
