package id.sch.smktanjungpriok2.kesiswaan.model;

public class Teacher {
    private int id;
    private Integer userId;
    private String nip;
    private String fullName;
    private String gender; // L / P
    private String phoneNumber;
    private boolean counselor;
    private Role userRole;

    public Teacher() {
    }

    public Teacher(int id, Integer userId, String nip, String fullName, String gender, String phoneNumber, boolean counselor) {
        this.id = id;
        this.userId = userId;
        this.nip = nip;
        this.fullName = fullName;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.counselor = counselor;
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

    public String getPhone() {
        return phoneNumber;
    }

    public void setPhone(String phone) {
        this.phoneNumber = phone;
    }

    public boolean isCounselor() {
        return counselor;
    }

    public void setCounselor(boolean counselor) {
        this.counselor = counselor;
    }

    public Role getUserRole() {
        return userRole;
    }

    public void setUserRole(Role userRole) {
        this.userRole = userRole;
    }

    @Override
    public String toString() {
        return fullName + (nip != null && !nip.isBlank() ? " (" + nip + ")" : "");
    }
}
