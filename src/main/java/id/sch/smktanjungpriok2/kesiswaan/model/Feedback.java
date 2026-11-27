package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Model entitas pesan aspirasi/masukan siswa (tabel feedbacks).
 */
public class Feedback {

    private int id;
    private int studentId;
    private Integer senderUserId;
    private String senderRole = "SISWA";
    private String senderDisplayName;
    private String senderIdentityNumber;
    private String studentNis;
    private String studentName;
    private String className;
    private int categoryId;
    private String categoryName;
    private Role defaultTargetRole;
    private String subject;
    private String content;
    private FeedbackStatus status = FeedbackStatus.BARU;
    private boolean hidden;
    private String createdAt;
    private int responseCount;
    private String latestResponseText;
    private String latestResponderName;

    public Feedback() {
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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Role getDefaultTargetRole() {
        return defaultTargetRole;
    }

    public void setDefaultTargetRole(Role defaultTargetRole) {
        this.defaultTargetRole = defaultTargetRole;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public FeedbackStatus getStatus() {
        return status;
    }

    public void setStatus(FeedbackStatus status) {
        this.status = status;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public void setResponseCount(int responseCount) {
        this.responseCount = responseCount;
    }

    public String getLatestResponseText() {
        return latestResponseText;
    }

    public void setLatestResponseText(String latestResponseText) {
        this.latestResponseText = latestResponseText;
    }

    public String getLatestResponderName() {
        return latestResponderName;
    }

    public void setLatestResponderName(String latestResponderName) {
        this.latestResponderName = latestResponderName;
    }

    public Integer getSenderUserId() {
        return senderUserId;
    }

    public void setSenderUserId(Integer senderUserId) {
        this.senderUserId = senderUserId;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public String getSenderDisplayName() {
        return senderDisplayName;
    }

    public void setSenderDisplayName(String senderDisplayName) {
        this.senderDisplayName = senderDisplayName;
    }

    public String getSenderIdentityNumber() {
        return senderIdentityNumber;
    }

    public void setSenderIdentityNumber(String senderIdentityNumber) {
        this.senderIdentityNumber = senderIdentityNumber;
    }

    public boolean isStudentSender() {
        return "SISWA".equalsIgnoreCase(senderRole) || (senderRole == null && studentId > 0);
    }
}
