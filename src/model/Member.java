package model;

public class Member {
    private int memberId;
    private String fullName;
    private String phone;
    private String email;

    public Member() {}
    public Member(int memberId, String fullName, String phone, String email) {
        this.memberId = memberId; 
        this.fullName = fullName; 
        this.phone = phone; 
        this.email = email;
    }

    public int getMemberId() { 
        return memberId; 
    }
    public void setMemberId(int memberId) {
        this.memberId = memberId; 
    }
    public String getFullName() { 
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName; 
    }
    public String getPhone() { 
        return phone; 
    }
    public void setPhone(String phone) { 
        this.phone = phone;
    }
    public String getEmail() { 
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
}