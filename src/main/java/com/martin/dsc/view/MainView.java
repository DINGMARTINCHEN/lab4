package com.martin.dsc.view;

import com.martin.dsc.controller.StudentController;
import com.martin.dsc.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.event.ListSelectionEvent;

public class MainView extends JPanel {
    private final StudentController controller;
    private final JTable studentTable;
    private final DefaultTableModel tableModel;

    // 新增：右侧详情面板组件
    private final JLabel photoLabel;
    private final JTextArea detailArea; // 用于显示基本信息
    private final JTextArea profileArea; // 新增：用于显示个人简介文件内容

    public MainView(StudentController controller) {
        this.controller = controller;
        this.setLayout(new BorderLayout(10, 10)); // 增加间距

        // --- 左侧：列表和操作按钮 (代码与上次相同) ---

        // 1. 表格模型
        String[] columnNames = {"学号", "姓名", "年龄", "专业"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);

        // 2. 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("添加学生");
        JButton editButton = new JButton("修改信息");
        JButton deleteButton = new JButton("删除学生");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // 左侧面板 (列表 + 按钮)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // --- 右侧：详细信息、照片和简介 ---

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridLayout(3, 1, 5, 5)); // 布局改为 3行1列
        rightPanel.setBorder(BorderFactory.createTitledBorder("学生详细信息"));

        // 1. 照片显示区域 (与上次相同)
        photoLabel = new JLabel("照片显示区", JLabel.CENTER);
        photoLabel.setPreferredSize(new Dimension(200, 200));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // 2. 详细信息文本区域 (基本信息)
        detailArea = new JTextArea(5, 20);
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        JScrollPane detailScrollPane = new JScrollPane(detailArea);

        // 3. 个人简介文本区域 (文件内容)
        profileArea = new JTextArea();
        profileArea.setEditable(false);
        profileArea.setLineWrap(true);
        profileArea.setBorder(BorderFactory.createTitledBorder("个人简介文件内容"));
        JScrollPane profileScrollPane = new JScrollPane(profileArea);

        rightPanel.add(photoLabel);      // 第一行：照片
        rightPanel.add(detailScrollPane); // 第二行：基本信息
        rightPanel.add(profileScrollPane);// 第三行：个人简介

        // --- 主布局：使用 JSplitPane 分割左右区域 (与上次相同) ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(500); // 初始分割位置
        this.add(splitPane, BorderLayout.CENTER);

        // --- 事件监听 (代码与上次相同) ---
        addButton.addActionListener(e -> controller.showAddEditView(null));
        editButton.addActionListener(e -> handleEditAction());
        deleteButton.addActionListener(e -> handleDeleteAction());
        studentTable.getSelectionModel().addListSelectionListener(this::handleSelectionChange);

        updateStudentList(controller.getStudents());
    }

    // ... handleSelectionChange, handleEditAction, handleDeleteAction 方法与上次相同 ...

    // 显示选中学生的详细信息、照片和个人简介
    private void showStudentDetails(String studentId) {
        controller.getStudentById(studentId).ifPresent(student -> {
            // 1. 更新基本信息文本
            String details = String.format(
                "学号: %s\n姓名: %s\n年龄: %d\n专业: %s\n照片路径: %s\n简介路径: %s\n",
                student.getStudentId(), student.getName(), student.getAge(),
                student.getMajor(), student.getPhotoPath(), student.getProfilePath()
            );
            detailArea.setText(details);

            // 2. 读取并显示照片 (与上次相同)
            String photoPath = student.getPhotoPath();
            if (photoPath != null && !photoPath.trim().isEmpty()) {
                File photoFile = new File(photoPath);
                if (photoFile.exists()) {
                    try {
                        ImageIcon icon = new ImageIcon(photoPath);
                        Image image = icon.getImage();
                        Image scaledImage = image.getScaledInstance(
                            photoLabel.getWidth(), photoLabel.getHeight(), Image.SCALE_SMOOTH
                        );
                        photoLabel.setIcon(new ImageIcon(scaledImage));
                        photoLabel.setText(null);
                    } catch (Exception e) {
                        photoLabel.setIcon(null);
                        photoLabel.setText("图片加载失败：" + e.getMessage());
                        System.err.println("Error loading image: " + e.getMessage());
                    }
                } else {
                    photoLabel.setIcon(null);
                    photoLabel.setText("照片文件不存在");
                }
            } else {
                photoLabel.setIcon(null);
                photoLabel.setText("无照片路径信息");
            }

            // 3. **新增：读取并显示个人简介文件内容**
            String profilePath = student.getProfilePath();
            if (profilePath != null && !profilePath.trim().isEmpty()) {
                File profileFile = new File(profilePath);
                if (profileFile.exists() && profileFile.isFile()) {
                    try {
                        // 使用 Java NIO 读取文件所有行
                        String content = Files.readString(Paths.get(profilePath));
                        profileArea.setText(content);
                    } catch (IOException e) {
                        profileArea.setText("读取个人简介文件失败：" + e.getMessage());
                        System.err.println("Error reading profile file: " + e.getMessage());
                    }
                } else {
                    profileArea.setText("个人简介文件不存在或不是文件。");
                }
            } else {
                profileArea.setText("无个人简介文件路径信息。");
            }
        });
    }

    // 清空右侧详情面板
    private void clearDetails() {
        detailArea.setText("");
        photoLabel.setIcon(null);
        photoLabel.setText("照片显示区");
        profileArea.setText(""); // 清空简介内容
    }

    // 接收Model数据，更新View显示 (代码与上次相同)
    public void updateStudentList(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentId(), s.getName(), s.getAge(), s.getMajor()});
        }
        clearDetails();
    }

    // ... handleEditAction, handleDeleteAction, updateStudentList 方法与上次相同 ...

    // 以下为未修改方法的占位符，请确保您使用完整 MainView.java 文件

    // 以下方法应该在您完整的 MainView.java 中存在，且与上次代码相同：
    private void handleSelectionChange(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                String studentId = (String) studentTable.getValueAt(selectedRow, 0);
                showStudentDetails(studentId);
            } else {
                clearDetails();
            }
        }
    }

    private void handleEditAction() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow != -1) {
            String studentId = (String) studentTable.getValueAt(selectedRow, 0);
            controller.showAddEditView(studentId);
        } else {
            JOptionPane.showMessageDialog(this, "请选择要修改的学生记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleDeleteAction() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow != -1) {
            String studentId = (String) studentTable.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除学号为 " + studentId + " 的学生吗？", "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (controller.handleDeleteStudent(studentId)) {
                    JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    updateStudentList(controller.getStudents());
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择要删除的学生记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}