package com.martin.dsc.model;

import java.io.Serializable;

// 实体类，实现Serializable以便未来可存储
public class Student implements Serializable {
    private final String studentId; // 学号 (作为唯一标识)
    private String name;      // 姓名
    private int age;          // 年龄
    private String major;     // 专业
    private String photoPath; // 照片文件路径
    private String profilePath; // 个人简介文件路径

    public Student(String studentId, String name, int age, String major, String photoPath, String profilePath) {
        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.major = major;
        this.photoPath = photoPath;
        this.profilePath = profilePath;
    }

    // --- Getters ---
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getMajor() { return major; }
    public String getPhotoPath() { return photoPath; }
    public String getProfilePath() { return profilePath; }

    // --- Setters (用于修改信息) ---
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setMajor(String major) { this.major = major; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public void setProfilePath(String profilePath) { this.profilePath = profilePath; }

    @Override
    public String toString() {
        return "学号: " + studentId + ", 姓名: " + name + ", 专业: " + major;
    }
}