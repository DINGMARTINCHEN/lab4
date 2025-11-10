package com.martin.dsc.controller;

import com.martin.dsc.model.Student;
import com.martin.dsc.model.StudentModel;
import com.martin.dsc.view.AddStudentView;
import com.martin.dsc.view.MainView;
import javax.swing.*;
import java.util.List;
import java.util.Optional;

// 控制器层核心，负责处理用户输入、调用Model、更新View
public class StudentController {
    private final StudentModel model;
    private MainView mainView;
    private AddStudentView addStudentView;
    private final JFrame mainFrame; // 主窗口引用，用于界面切换

    public StudentController(StudentModel model, JFrame mainFrame) {
        this.model = model;
        this.mainFrame = mainFrame;
    }

    public void setMainView(MainView mainView) {
        this.mainView = mainView;
    }

    public void setAddStudentView(AddStudentView addStudentView) {
        this.addStudentView = addStudentView;
    }

    // 启动系统，显示主界面
    public void start() {
        showMainView();
    }

    // 显示主界面 (学生列表)
    public void showMainView() {
        mainFrame.getContentPane().removeAll();
        mainFrame.setTitle("学生信息管理系统 - 主界面");
        mainView.updateStudentList(model.getAllStudents());
        mainFrame.add(mainView);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    // 显示添加/修改界面
    public void showAddEditView(String studentId) {
        mainFrame.getContentPane().removeAll();
        mainFrame.setTitle(studentId == null ? "学生信息管理系统 - 添加学生" : "学生信息管理系统 - 修改学生");
        
        Student studentToEdit = null;
        if (studentId != null) {
             Optional<Student> studentOpt = model.getStudentById(studentId);
             studentToEdit = studentOpt.orElse(null);
        }
        
        addStudentView.setStudentData(studentToEdit); // 设置要修改的数据
        mainFrame.add(addStudentView);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    // 处理“保存”（添加或修改）操作
    public boolean handleSaveStudent(String id, String name, int age, String major, String photoPath, String profilePath, boolean isNew) {
        if (isNew) {
            // 添加新学生
            Student newStudent = new Student(id, name, age, major, photoPath, profilePath);
            return model.addStudent(newStudent);
        } else {
            // 修改现有学生
            return model.updateStudent(id, name, age, major, photoPath, profilePath);
        }
    }
    public String getStudentPhotoPath(String studentId) {
    Optional<Student> studentOpt = model.getStudentById(studentId);
    if (studentOpt.isPresent()) {
        return studentOpt.get().getPhotoPath();
    }
    return null;
}

    // 处理“删除”操作
    public boolean handleDeleteStudent(String studentId) {
        return model.deleteStudent(studentId);
    }
    
    // 获取学生列表供View刷新
    public List<Student> getStudents() {
        return model.getAllStudents();
    }
    
    // 根据ID获取学生信息
    public Optional<Student> getStudentById(String studentId) {
        return model.getStudentById(studentId);
    }
}