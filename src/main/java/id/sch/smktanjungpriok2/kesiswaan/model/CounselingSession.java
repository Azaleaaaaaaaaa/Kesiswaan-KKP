package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entitas sesi bimbingan konseling privat Guru BK dengan siswa.
 */
public class CounselingSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private String studentNis;
    private String studentName;
    private String className;
    private int counselorTeacherId;
    private String counselorName;
    private String sessionDate;
    private String problemCategory;
    private String discussionSummary;
    private String actionPlan;
    private CounselingStatus status;

    public CounselingSession() {
        this.status = CounselingStatus.BARU;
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

    public int getCounselorTeacherId() {
        return counselorTeacherId;
    }

    public void setCounselorTeacherId(int counselorTeacherId) {
        this.counselorTeacherId = counselorTeacherId;
    }

    public String getCounselorName() {
        return counselorName;
    }

    public void setCounselorName(String counselorName) {
        this.counselorName = counselorName;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(String sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getProblemCategory() {
        return problemCategory;
    }

    public void setProblemCategory(String problemCategory) {
        this.problemCategory = problemCategory;
    }

    public String getDiscussionSummary() {
        return discussionSummary;
    }

    public void setDiscussionSummary(String discussionSummary) {
        this.discussionSummary = discussionSummary;
    }

    public String getActionPlan() {
        return actionPlan;
    }

    public void setActionPlan(String actionPlan) {
        this.actionPlan = actionPlan;
    }

    public CounselingStatus getStatus() {
        return status;
    }

    public void setStatus(CounselingStatus status) {
        this.status = status != null ? status : CounselingStatus.BARU;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CounselingSession that = (CounselingSession) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
