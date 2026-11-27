package id.sch.smktanjungpriok2.kesiswaan.model;

/**
 * Model entitas tanggapan resmi sekolah atas aspirasi siswa (tabel feedback_responses).
 */
public class FeedbackResponse {

    private int id;
    private int feedbackId;
    private int responderUserId;
    private String responderName;
    private Role responderRole;
    private String responseText;
    private String createdAt;

    public FeedbackResponse() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    public int getResponderUserId() {
        return responderUserId;
    }

    public void setResponderUserId(int responderUserId) {
        this.responderUserId = responderUserId;
    }

    public String getResponderName() {
        return responderName;
    }

    public void setResponderName(String responderName) {
        this.responderName = responderName;
    }

    public Role getResponderRole() {
        return responderRole;
    }

    public void setResponderRole(Role responderRole) {
        this.responderRole = responderRole;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
