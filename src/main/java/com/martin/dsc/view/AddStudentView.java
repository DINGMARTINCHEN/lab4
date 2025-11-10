package com.martin.dsc.view;

import com.martin.dsc.controller.StudentController;
import com.martin.dsc.model.Student;

import javax.swing.*;
import java.awt.*;

public class AddStudentView extends JPanel {
    private final StudentController controller;
    private final JTextField idField, nameField, ageField, majorField, photoPathField, profilePathField;
    private final JButton saveButton, backButton;
    private boolean isNewStudent = true; // 标志是添加还是修改

    public AddStudentView(StudentController controller) {
        this.controller = controller;
        this.setLayout(new BorderLayout());

        // --- 表单部分 ---
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        idField = new JTextField(20);
        nameField = new JTextField(20);
        ageField = new JTextField(20);
        majorField = new JTextField(20);
        photoPathField = new JTextField(20);
        profilePathField = new JTextField(20);

        formPanel.add(new JLabel("学号 (*):"));
        formPanel.add(idField);
        formPanel.add(new JLabel("姓名 (*):"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("年龄:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("专业:"));
        formPanel.add(majorField);
        formPanel.add(new JLabel("照片路径:"));
        formPanel.add(photoPathField);
        formPanel.add(new JLabel("简介路径:"));
        formPanel.add(profilePathField);
        
        // --- 按钮部分 ---
        JPanel buttonPanel = new JPanel();
        saveButton = new JButton("保存");
        backButton = new JButton("返回主界面");
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);

        this.add(formPanel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

        // --- 事件监听 ---
        saveButton.addActionListener(e -> saveAction());
        backButton.addActionListener(e -> controller.showMainView());
    }

    // 设置表单数据 (用于修改时加载数据)
    public void setStudentData(Student student) {
        if (student == null) {
            // 添加模式
            isNewStudent = true;
            idField.setText("");
            idField.setEditable(true); // 学号可编辑
            nameField.setText("");
            ageField.setText("");
            majorField.setText("");
            photoPathField.setText("src/main/java/com/martin/dsc/photo/<学号>.jpg");
            profilePathField.setText("src/main/java/com/martin/dsc/profile/<学号>.txt");
        } else {
            // 修改模式
            isNewStudent = false;
            idField.setText(student.getStudentId());
            idField.setEditable(false); // 学号不可修改
            nameField.setText(student.getName());
            ageField.setText(String.valueOf(student.getAge()));
            majorField.setText(student.getMajor());
            photoPathField.setText(student.getPhotoPath());
            profilePathField.setText(student.getProfilePath());
        }
        saveButton.setText(isNewStudent ? "添加" : "修改");
    }

    // 保存操作，委托给Controller
    private void saveAction() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException e) {
            age = 0; // 默认值
        }
        String major = majorField.getText().trim();
        String photo = photoPathField.getText().trim();
        String profile = profilePathField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "学号和姓名不能为空。", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = controller.handleSaveStudent(id, name, age, major, photo, profile, isNewStudent);

        if (success) {
            JOptionPane.showMessageDialog(this, (isNewStudent ? "添加" : "修改") + "成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            controller.showMainView(); // 保存成功后返回主列表
        } else {
            String msg = isNewStudent ? "添加失败！学号可能已存在。" : "修改失败！记录不存在。";
            JOptionPane.showMessageDialog(this, msg, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}