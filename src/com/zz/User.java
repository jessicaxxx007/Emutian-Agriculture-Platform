package com.zz;

// 用户
public class User {

    private int userId;
    private String username;
    private String password;
    private String phone;
    private String role;
    private String image;
    private String address;
    private String specialty;
    private String registerTime;

    // 构造方法
    public User() {
    }

    public User(int userId, String phone, String image, String address, String specialty) {
        this.userId = userId;
        this.phone = phone;
        this.image = image;
        this.address = address;
        this.specialty = specialty;
    }

    public User(String username, String password, String phone, String role, String registerTime) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.role = role;
        this.registerTime = registerTime;
    }

    // getter/setter
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImage() {
        return image;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setRegisterTime(String registerTime) {
        this.registerTime = registerTime;
    }

    public String getRegisterTime() {
        return registerTime;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' + // 注意：实际生产环境中密码通常不打印，此处仅为示例
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", registerTime='" + registerTime + '\'' +
                '}';
    }

}