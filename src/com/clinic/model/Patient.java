package com.clinic.model;

import java.time.LocalDateTime;

public class Patient {
    private int id;
    private String fullName;
    private int age;
    private String phone;
    private String gender;
    private String address;
    private LocalDateTime createdAt;

    public Patient() {}

    public Patient(int id, String fullName, int age, String phone, String gender, String address) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.phone = phone;
        this.gender = gender;
        this.address = address;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return id + " - " + fullName + " (" + phone + ")";
    }
}
