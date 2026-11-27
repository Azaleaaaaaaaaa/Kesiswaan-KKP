package id.sch.smktanjungpriok2.kesiswaan.model.importdata;

/**
 * Model DTO representasi satu baris data siswa yang dibaca dari lembar kerja Excel.
 */
public class StudentImportRow {

    private int rowNum;
    private String nis;
    private String nisn;
    private String fullName;
    private String gender;
    private String className;
    private Integer classId;
    private String birthPlace;
    private String birthDate;
    private String religion;
    private String address;
    private String phoneNumber;
    private String parentName;
    private String parentPhone;
    private String status;

    private ImportStatus validationStatus;
    private String validationMessage;
    private Integer existingStudentId;

    public StudentImportRow() {
        this.status = "AKTIF";
        this.validationStatus = ImportStatus.VALID;
        this.validationMessage = "Siap disimpan";
    }

    public int getRowNum() {
        return rowNum;
    }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public void setBirthPlace(String birthPlace) {
        this.birthPlace = birthPlace;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getReligion() {
        return religion;
    }

    public void setReligion(String religion) {
        this.religion = religion;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Integer getExistingStudentId() {
        return existingStudentId;
    }

    public void setExistingStudentId(Integer existingStudentId) {
        this.existingStudentId = existingStudentId;
    }
}
