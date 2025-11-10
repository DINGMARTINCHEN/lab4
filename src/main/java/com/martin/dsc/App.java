package com.martin.dsc;

import com.martin.dsc.controller.StudentController;
import com.martin.dsc.model.StudentModel;
import com.martin.dsc.view.AddStudentView;
import com.martin.dsc.view.MainView;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Swing 应用程序应在事件调度线程(EDT)上运行
        SwingUtilities.invokeLater(() -> {
            // 1. 创建主窗口 (JFrame)
            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null); // 居中显示

            // 2. 实例化 Model
            StudentModel model = new StudentModel();

            // 3. 实例化 Controller，并传入主窗口
            StudentController controller = new StudentController(model, frame);

            // 4. 实例化 View
            MainView mainView = new MainView(controller);
            AddStudentView addStudentView = new AddStudentView(controller);

            // 5. 将 View 注入 Controller
            controller.setMainView(mainView);
            controller.setAddStudentView(addStudentView);

            // 6. 启动应用
            controller.start();
            
            frame.setVisible(true);
        });
    }
}