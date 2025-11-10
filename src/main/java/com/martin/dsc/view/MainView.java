package com.martin.dsc.view;

import com.martin.dsc.controller.StudentController;
import com.martin.dsc.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.swing.event.ListSelectionEvent;

public class MainView extends JPanel {
    private final StudentController controller;
    private final JTable studentTable;
    private final DefaultTableModel tableModel;

    // 新增：右侧详情面板组件
    private final JLabel photoLabel;
    private final JTextArea detailArea;

    public MainView(StudentController controller) {
        this.controller = controller;
        this.setLayout(new BorderLayout(10, 10)); // 增加间距

        // --- 左侧：列表和操作按钮 ---

        // 1. 表格模型
        String[] columnNames = {"学号", "姓名", "年龄", "专业"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格内容不可编辑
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

        // --- 右侧：详细信息和照片 ---

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("学生详细信息"));

        // 照片显示区域
        photoLabel = new JLabel("照片显示区", JLabel.CENTER);
        photoLabel.setPreferredSize(new Dimension(200, 200));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // 详细信息文本区域
        detailArea = new JTextArea(5, 20);
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        JScrollPane detailScrollPane = new JScrollPane(detailArea);

        rightPanel.add(photoLabel, BorderLayout.NORTH);
        rightPanel.add(detailScrollPane, BorderLayout.CENTER);

        // --- 主布局：使用 JSplitPane 分割左右区域 ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(500); // 初始分割位置
        this.add(splitPane, BorderLayout.CENTER);

        // --- 事件监听 (View将用户操作委托给Controller) ---
        addButton.addActionListener(e -> controller.showAddEditView(null));

        editButton.addActionListener(e -> handleEditAction());
        deleteButton.addActionListener(e -> handleDeleteAction());

        // 监听表格行选中事件，实现点击行显示照片和详情
        studentTable.getSelectionModel().addListSelectionListener(this::handleSelectionChange);

        // 初始加载列表
        updateStudentList(controller.getStudents());
    }

    // 处理表格行选中事件
    private void handleSelectionChange(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) { // 确保只在最终选择时触发
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                String studentId = (String) studentTable.getValueAt(selectedRow, 0);
                showStudentDetails(studentId);
            } else {
                clearDetails();
            }
        }
    }

    // 显示选中学生的详细信息和照片
    private void showStudentDetails(String studentId) {
        controller.getStudentById(studentId).ifPresent(student -> {
            // 1. 更新详细信息文本
            String details = String.format(
                "学号: %s\n姓名: %s\n年龄: %d\n专业: %s\n照片路径: %s\n简介路径: %s\n",
                student.getStudentId(), student.getName(), student.getAge(),
                student.getMajor(), student.getPhotoPath(), student.getProfilePath()
            );
            detailArea.setText(details);

            // 2. 读取并显示照片
            String photoPath = student.getPhotoPath();
            if (photoPath != null && !photoPath.trim().isEmpty()) {
                File photoFile = new File(photoPath);
                if (photoFile.exists()) {
                    try {
                        // 使用 ImageIcon 读取图片
                        ImageIcon icon = new ImageIcon(photoPath);

                        // 缩放图片以适应 JLabel
                        Image image = icon.getImage();
                        Image scaledImage = image.getScaledInstance(
                            photoLabel.getWidth(), photoLabel.getHeight(), Image.SCALE_SMOOTH
                        );
                        photoLabel.setIcon(new ImageIcon(scaledImage));
                        photoLabel.setText(null); // 清除文本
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
        });
    }

    // 清空右侧详情面板
    private void clearDetails() {
        detailArea.setText("");
        photoLabel.setIcon(null);
        photoLabel.setText("照片显示区");
    }

    // 接收Model数据，更新View显示
    public void updateStudentList(List<Student> students) {
        tableModel.setRowCount(0); // 清空现有数据
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentId(), s.getName(), s.getAge(), s.getMajor()});
        }
        clearDetails(); // 刷新列表时清空详情
    }

    // 处理修改操作
    private void handleEditAction() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow != -1) {
            String studentId = (String) studentTable.getValueAt(selectedRow, 0);
            controller.showAddEditView(studentId);
        } else {
            JOptionPane.showMessageDialog(this, "请选择要修改的学生记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 处理删除操作
    private void handleDeleteAction() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow != -1) {
            String studentId = (String) studentTable.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除学号为 " + studentId + " 的学生吗？", "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (controller.handleDeleteStudent(studentId)) {
                    JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    updateStudentList(controller.getStudents()); // 重新加载列表
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择要删除的学生记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}