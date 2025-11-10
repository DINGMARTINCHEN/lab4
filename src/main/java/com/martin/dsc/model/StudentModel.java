package com.martin.dsc.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 模型层核心，负责数据管理和业务逻辑
public class StudentModel {
    // 内存集合方式存储数据
    private final List<Student> students = new ArrayList<>();

    // 模拟数据初始化
    public StudentModel() {
        students.add(new Student("23090200150", "丁士程", 20, "软件工程", "src/main/java/com/martin/dsc/photo/23090200150.jpg", "src/main/java/com/martin/dsc/profile/23090200150.txt"));
    }

    // 1. 添加学生信息
    public boolean addStudent(Student student) {
        // 检查学号是否已存在
        if (getStudentById(student.getStudentId()).isPresent()) {
            return false; // 学号已存在，添加失败
        }
        students.add(student);
        return true; // 添加成功
    }

    // 2. 查看所有学生列表
    public List<Student> getAllStudents() {
        return new ArrayList<>(students); // 返回副本防止外部直接修改
    }

    // 3. 根据学号查找学生
    public Optional<Student> getStudentById(String studentId) {
        return students.stream()
                       .filter(s -> s.getStudentId().equals(studentId))
                       .findFirst();
    }

    // 4. 删除学生信息
    public boolean deleteStudent(String studentId) {
        return students.removeIf(s -> s.getStudentId().equals(studentId));
    }

    // 5. 修改学生信息 (根据学号修改其他内容)
    public boolean updateStudent(String studentId, String name, int age, String major, String photoPath, String profilePath) {
        Optional<Student> studentOpt = getStudentById(studentId);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            student.setName(name);
            student.setAge(age);
            student.setMajor(major);
            student.setPhotoPath(photoPath);
            student.setProfilePath(profilePath);
            return true;
        }
        return false;
    }
}