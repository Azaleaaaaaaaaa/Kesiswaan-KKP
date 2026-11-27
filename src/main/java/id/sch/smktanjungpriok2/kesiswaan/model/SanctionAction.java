package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entitas tindak lanjut dan sanksi atas suatu pelanggaran siswa.
 */
public class SanctionAction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int violationId;
    private String actionType;
    private String notes;
    private SanctionStatus status;
    private String followUpDate;
    private Integer handledByTeacherId;
    private String handlerName;

    public SanctionAction() {
        this.status = SanctionStatus.PROSES;
    }

    public SanctionAction(int id, int violationId, String actionType, String notes, SanctionStatus status,
                          String followUpDate, Integer handledByTeacherId, String handlerName) {
        this.id = id;
        this.violationId = violationId;
        this.actionType = actionType;
        this.notes = notes;
        this.status = status != null ? status : SanctionStatus.PROSES;
        this.followUpDate = followUpDate;
        this.handledByTeacherId = handledByTeacherId;
        this.handlerName = handlerName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getViolationId() {
        return violationId;
    }

    public void setViolationId(int violationId) {
        this.violationId = violationId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public SanctionStatus getStatus() {
        return status;
    }

    public void setStatus(SanctionStatus status) {
        this.status = status != null ? status : SanctionStatus.PROSES;
    }

    public String getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(String followUpDate) {
        this.followUpDate = followUpDate;
    }

    public Integer getHandledByTeacherId() {
        return handledByTeacherId;
    }

    public void setHandledByTeacherId(Integer handledByTeacherId) {
        this.handledByTeacherId = handledByTeacherId;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SanctionAction that = (SanctionAction) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
