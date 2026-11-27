package id.sch.smktanjungpriok2.kesiswaan.model.importdata;

import id.sch.smktanjungpriok2.kesiswaan.model.Role;

/**
 * Model DTO representasi satu baris data guru yang dibaca dari lembar kerja Excel.
 */
public class TeacherImportRow {

    private int rowNum;
    private String nip;
    private String fullName;
    private String gender;
    private String phoneNumber;
    private boolean counselor;
    private Role role;

    private ImportStatus validationStatus;
    private String validationMessage;
    private Integer existingTeacherId;

    public TeacherImportRow() {
        this.counselor = false;
        this.role = Role.GURU;
        this.validationStatus = ImportStatus.VALID;
        this.validationMessage = "Siap disimpan";
    }

    public int getRowNum() {
        return rowNum;
    }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isCounselor() {
        return counselor || role == Role.GURU_BK;
    }

    public void setCounselor(boolean counselor) {
        this.counselor = counselor;
        if (counselor && (this.role == null || this.role == Role.GURU)) {
            this.role = Role.GURU_BK;
        }
    }

    public Role getRole() {
        return role != null ? role : (counselor ? Role.GURU_BK : Role.GURU);
    }

    public void setRole(Role role) {
        this.role = role;
        if (role == Role.GURU_BK) {
            this.counselor = true;
        }
    }

    public ImportStatus getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(ImportStatus validationStatus) {
        this.validationStatus = validationStatus;
    }

    public String getValidationMessage() {
        return validationMessage;
    }

    public void setValidationMessage(String validationMessage) {
        this.validationMessage = validationMessage;
    }

    public Integer getExistingTeacherId() {
        return existingTeacherId;
    }

    public void setExistingTeacherId(Integer existingTeacherId) {
        this.existingTeacherId = existingTeacherId;
    }
}
