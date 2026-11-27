package id.sch.smktanjungpriok2.kesiswaan.model;

public class Student {
    private int id;
    private Integer userId;
    private String nis;
    private String nisn;
    private String fullName;
    private String gender; // L / P
    private String birthPlace;
    private String birthDate;
    private String religion;
    private String address;
    private String phoneNumber;
    private String parentName;
    private String parentPhone;
    private String status; // AKTIF, LULUS, PINDAH, DROPOUT

    // Relasi untuk kelas aktif saat ini
    private Integer currentClassId;
    private String currentClassName;

    public Student() {
        this.status = "AKTIF";
    }

    public Student(int id, Integer userId, String nis, String nisn, String fullName, String gender, String status) {
        this.id = id;
        this.userId = userId;
        this.nis = nis;
        this.nisn = nisn;
        this.fullName = fullName;
        this.gender = gender;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public Integer getCurrentClassId() {
        return currentClassId;
    }

    public void setCurrentClassId(Integer currentClassId) {
        this.currentClassId = currentClassId;
    }

    public String getCurrentClassName() {
        return currentClassName;
    }

    public void setCurrentClassName(String currentClassName) {
        this.currentClassName = currentClassName;
    }

    @Override
    public String toString() {
        return fullName + " (" + nis + ")";
    }
}
