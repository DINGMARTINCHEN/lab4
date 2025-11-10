好的，根据您提供的\*\*《实验4 软件系统结构及其应用》**实验报告模板和要求，我将为您设计并生成一个基于**MVC（Model-View-Controller）**架构和**Java Swing GUI\*\*的简单学生信息管理系统代码。

由于实验要求中提到**数据存储采用简单的内存集合方式**，因此我的代码将使用`List<Student>`来实现数据存储，不涉及数据库操作。

请注意：**类结构图（UML）无法直接生成，我会在类结构图分析**部分以文字描述其关系。

-----

## 💻 实验4：软件系统结构及其应用

### 一、实验目的

通过实验加深对软件体系结构发展及现状的了解，掌握常用软件体系结构的概念、原理并能正确将其应用到软件系统的分析及设计过程。通过编码实现对 MVC 体系结构在学生信息管理系统中的应用进行验证。

### 二、系统分析及体系结构确定

本实验要求设计一个简单的**学生信息管理系统**，实现\*\*增（添加）、查（查看列表）、删（删除）、改（修改）\*\*的基本功能，并采用 **MVC 体系结构 + GUI** 实现。

  * **体系结构确定：** **MVC（Model-View-Controller）**
  * **原因：** MVC 模式将应用程序划分为三个相互独立的组成部分，有利于**职责分离**、**模块化**和**代码维护**。在本 GUI 应用中，它能很好地分离数据逻辑、界面展示和用户交互处理。
      * **Model（模型）：** 处理数据和业务逻辑 (e.g., 添加、删除学生)。
      * **View（视图）：** 负责界面的显示 (GUI)。
      * **Controller（控制器）：** 处理用户输入，并协调 Model 和 View 的交互。

### 三、所用体系结构的类结构图分析

以下是对 MVC 各层核心类的分析和它们之间的关系描述：

#### 1\. 模型层（Model）类结构分析

| 类名 | 职责 |
| :--- | :--- |
| **Student** | 这是一个实体类，用于封装学生个体的基本信息（如学号、姓名、年龄、专业等属性）。它相当于对现实中 “学生” 这一概念在程序里的映射，是数据的基本载体。 |
| **StudentModel** | 作为模型层的核心管理类，负责对学生数据进行整体的操作和管理。它内部维护一个学生对象的集合，并提供**添加、删除、查询、更新**学生信息等业务逻辑方法，是系统数据处理的核心。 |
| **类间关系** | **`StudentModel`** 类与 **`Student`** 类是**聚合关系**。`StudentModel` 依赖 `Student` 类来构建和管理学生信息集合，通过操作 `Student` 对象来实现各种业务逻辑。 |

#### 2\. 视图层（View）类结构分析

| 类名 | 职责 |
| :--- | :--- |
| **MainView** | **（主视图/信息查询结果显示）** 负责系统的主界面显示，通常包含导航按钮（如“添加学生”、“查看列表”）以及**学生列表的展示区域**。它负责数据的可视化，并将用户操作（如点击按钮）通知给控制器。 |
| **AddStudentView** | **（添加/修改学生视图）** 负责显示用于输入或修改单个学生信息（学号、姓名、年龄等）的表单界面。它将用户输入的数据收集起来，等待控制器处理。 |
| **类间关系** | **`MainView`** 和 **`AddStudentView`** 之间无直接耦合关系。它们都持有 **`StudentController`** 的引用，以便将用户操作（事件）发送给控制器。它们依赖于 Model 的数据变化来刷新自身显示。 |

#### 3\. 控制器层（Controller）类结构分析

| 类名 | 职责 |
| :--- | :--- |
| **StudentController** | **（核心控制器）** 是 View 和 Model 之间的桥梁。它负责接收 View 层的用户操作事件（如“点击添加”按钮），调用 **`StudentModel`** 中的相应业务逻辑方法（如 `addStudent()`）来修改数据，并根据需要指示 **View** 层进行更新或切换界面。 |
| **类间关系** | **`StudentController`** 聚合（持有）**`StudentModel`** 的实例，并持有 **`MainView`** 和 **`AddStudentView`** 的实例。它通过调用 Model 的方法来操作数据，通过调用 View 的方法来更新界面。 |

### 四、体系结构的实现（Java Swing + MVC）

以下是基于 Java Swing 的 MVC 架构实现的代码。请将以下代码分别保存为对应的 Java 文件 (`Student.java`, `StudentModel.java`, `StudentController.java`, `MainView.java`, `AddStudentView.java`, `App.java`)。

#### 1\. Model 层实现

**`Student.java` (实体类)**

```java
import java.io.Serializable;

// 实体类，实现Serializable以便未来可存储
public class Student implements Serializable {
    private String studentId; // 学号 (作为唯一标识)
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
```

**`StudentModel.java` (核心业务逻辑类)**

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 模型层核心，负责数据管理和业务逻辑
public class StudentModel {
    // 内存集合方式存储数据
    private final List<Student> students = new ArrayList<>();

    // 模拟数据初始化
    public StudentModel() {
        students.add(new Student("2021001", "张三", 20, "软件工程", "D:/photo/zs.jpg", "D:/profile/zs.txt"));
        students.add(new Student("2021002", "李四", 21, "网络工程", "D:/photo/ls.jpg", "D:/profile/ls.txt"));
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
```

#### 2\. Controller 层实现

**`StudentController.java` (控制器类)**

```java
import javax.swing.*;
import java.util.List;
import java.util.Optional;

// 控制器层核心，负责处理用户输入、调用Model、更新View
public class StudentController {
    private final StudentModel model;
    private MainView mainView;
    private AddStudentView addStudentView;
    private JFrame mainFrame; // 主窗口引用，用于界面切换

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
```

#### 3\. View 层实现

**`MainView.java` (主视图/学生列表显示)**

```java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainView extends JPanel {
    private final StudentController controller;
    private final JTable studentTable;
    private final DefaultTableModel tableModel;

    public MainView(StudentController controller) {
        this.controller = controller;
        this.setLayout(new BorderLayout());

        // 1. 表格模型
        String[] columnNames = {"学号", "姓名", "年龄", "专业"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        
        // 2. 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("添加学生");
        JButton editButton = new JButton("修改信息");
        JButton deleteButton = new JButton("删除学生");
        JButton refreshButton = new JButton("刷新列表");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // 3. 布局
        this.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

        // 4. 事件监听 (View将用户操作委托给Controller)
        addButton.addActionListener(e -> controller.showAddEditView(null));
        
        refreshButton.addActionListener(e -> updateStudentList(controller.getStudents()));

        editButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                String studentId = (String) studentTable.getValueAt(selectedRow, 0);
                controller.showAddEditView(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "请选择要修改的学生记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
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
        });

        updateStudentList(controller.getStudents());
    }

    // 接收Model数据，更新View显示 (View的刷新方法)
    public void updateStudentList(List<Student> students) {
        tableModel.setRowCount(0); // 清空现有数据
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentId(), s.getName(), s.getAge(), s.getMajor()});
        }
    }
}
```

**`AddStudentView.java` (添加/修改视图)**

```java
import javax.swing.*;
import java.awt.*;

public class AddStudentView extends JPanel {
    private final StudentController controller;
    private JTextField idField, nameField, ageField, majorField, photoPathField, profilePathField;
    private JButton saveButton, backButton;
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
            photoPathField.setText("D:/photo/default.jpg"); // 默认路径
            profilePathField.setText("D:/profile/default.txt"); // 默认路径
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
```

#### 4\. 启动类

**`App.java` (程序入口)**

```java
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
```

### 五、实验结果和可能的改进

#### 1\. 实验结果分析

  * **体系结构验证：** 代码成功实现了 Model、View 和 Controller 的分离：
      * **`Student`** 和 **`StudentModel`** 仅关注数据和业务逻辑，不包含任何 GUI 代码。
      * **`MainView`** 和 **`AddStudentView`** 仅负责界面展示和收集用户输入，不包含核心业务逻辑。
      * **`StudentController`** 充当两者之间的中介，接收 View 的事件，调用 Model 的方法，并指示 View 刷新。
  * **功能实现：** 实现了所有要求的基本功能：
      * ✅ **添加学生信息**
      * ✅ **查看学生列表**
      * ✅ **删除学生信息** (根据学号)
      * ✅ **修改学生信息** (根据学号)
      * ✅ **GUI 实现** (主界面、添加/修改界面)
  * **数据存储：** 按照要求使用了简单的**内存集合** (`ArrayList`) 方式进行数据存储。

#### 2\. 可能的改进

  * **实现 Observer 模式：** 尽管当前实现分离了职责，但 View 仍需显式调用 `controller.updateStudentList()` 来刷新。更标准的 MVC/MVP 做法是让 **View 注册为 Model 的观察者**，当 Model 数据改变时自动通知 View 刷新，进一步解耦。
  * **持久化存储：** 将内存集合存储替换为**文件存储（如序列化到文件）或数据库连接（如 SQLite/MySQL）**，使得应用关闭后数据不会丢失。
  * **照片/简介文件的实际操作：** 实验中只存储了照片和简介的路径，实际应用中应添加功能来**读取、显示和管理**这些文件。
  * **输入验证：** 增强表单的输入校验，例如确保学号是唯一、年龄是数字且在合理范围等。
  * **更专业的 GUI 框架：** 可以考虑使用 **JavaFX** 或其他更现代的 GUI 框架替代老旧的 Swing，以获得更美观的界面和更强大的功能。

-----

## 运行结果截图

*请将运行结果截图替换此部分，并附上相应的文字说明。*

**示例截图（需要自行运行代码生成）：**

1.  **主界面（学生列表）：** 2.  **添加学生界面：** 3.  **修改学生界面：** 4.  **删除确认提示：**