1) 架构选择（结论）
- 采用 MVC（Model-View-Controller）架构，界面使用 Java Swing。理由：项目需求是一个 GUI 的学生信息管理系统，MVC 能清晰分离数据（Model）、界面（View）与交互控制（Controller），便于维护、测试和扩展。

2) 体系结构原理及职责分析
- 原理：将应用划分为三层，View 负责展示与接收用户输入，Model 负责数据与业务逻辑，Controller 负责协调 View 与 Model 之间的交互。优点：职责分离、低耦合、易扩展。
- 各部分职责（与项目文件对应）：
  - Model：`src/main/java/com/martin/dsc/model/Student.java`（实体），`src/main/java/com/martin/dsc/model/StudentModel.java`（数据管理：add/get/update/delete、内存集合）。
  - View：`src/main/java/com/martin/dsc/view/MainView.java`（主界面列表与按钮），`src/main/java/com/martin/dsc/view/AddStudentView.java`（添加/修改表单）。
  - Controller：`src/main/java/com/martin/dsc/controller/StudentController.java`（接收事件、调用 Model、切换/刷新 View）。
  - 启动类：`src/main/java/com/martin/dsc/App.java`（创建窗口、注入依赖、启动）。
- 类结构简要分析：`StudentModel` 聚合 `Student`；`StudentController` 持有 `StudentModel`、`MainView`、`AddStudentView`；`View` 持有 `StudentController` 的引用并把用户操作委托给 Controller。

3) 实现说明、运行及 PlantUML 图
- 实现说明（简短）：
  - 数据存储采用内存 `List<Student>`，无数据库，符合实验要求。
  - View 使用 Swing 组件（JTable、JPanel、JButton、JTextField 等），通过 Controller 切换面板并调用 Model 方法完成增删改查。
  - 项目已有实现文件路径如上（直接使用现有文件即可运行）。

- 运行（在项目根目录）：
  1. 编译：`mvn -q -DskipTests package`
  2. 运行（编译后）：`java -cp target/classes com.martin.dsc.App`
  3. 或在 IntelliJ 中右键 `src/main/java/com/martin/dsc/App.java` 运行。

- 截图（Windows）：使用系统截图工具即可，例如按 `Win + Shift + S` 选择区域并保存到文件，将该图片插入实验报告中。

- PlantUML：下面给出系统的组件图与类图。先简要说明每个图的用途，然后给出 PlantUML 源码（可粘贴到 PlantUML 在线编辑器或本地工具生成图片）。

说明：组件图展示高层模块与启动流程；类图展示主要类与关系。

PlantUML — 组件图
```plantuml
@startuml
package "应用启动" {
  [App] --> [StudentController] : 初始化 / 注入
}

package "控制与业务" {
  [StudentController] --> [StudentModel] : 调用业务方法
  [StudentController] --> [MainView] : 更新UI / 切换视图
  [StudentController] --> [AddStudentView] : 更新UI / 切换视图
}

package "视图 (Swing)" {
  [MainView] --> [StudentController] : 事件委托
  [AddStudentView] --> [StudentController] : 事件委托
}

package "资源" {
  [photo/profile files]
  [StudentModel] ..> [photo/profile files] : 存储路径引用
}

note right of App
  启动流程：App -> 创建Model, Controller, Views -> controller.start()
end note
@enduml
```

PlantUML — 类图
```plantuml
@startuml
package com.martin.dsc {
  class Student {
    -String studentId
    -String name
    -int age
    -String major
    -String photoPath
    -String profilePath
    +getStudentId()
    +getName()
    +getAge()
    +getMajor()
    +getPhotoPath()
    +getProfilePath()
    +setName()
    +setAge()
    +setMajor()
    +setPhotoPath()
    +setProfilePath()
  }

  class StudentModel {
    -List<Student> students
    +StudentModel()
    +boolean addStudent(Student)
    +List<Student> getAllStudents()
    +Optional<Student> getStudentById(String)
    +boolean deleteStudent(String)
    +boolean updateStudent(String, String, int, String, String, String)
  }

  class StudentController {
    -StudentModel model
    -MainView mainView
    -AddStudentView addStudentView
    -JFrame mainFrame
    +StudentController(StudentModel, JFrame)
    +void start()
    +void showMainView()
    +void showAddEditView(String)
    +boolean handleSaveStudent(...)
    +boolean handleDeleteStudent(String)
    +List<Student> getStudents()
    +Optional<Student> getStudentById(String)
  }

  class MainView {
    -StudentController controller
    -JTable studentTable
    -DefaultTableModel tableModel
    +MainView(StudentController)
    +void updateStudentList(List<Student>)
  }

  class AddStudentView {
    -StudentController controller
    -JTextField idField, nameField, ageField, majorField, photoPathField, profilePathField
    +AddStudentView(StudentController)
    +void setStudentData(Student)
  }

  class App {
    +static void main(String[] args)
  }

  StudentModel "1" *-- "0..*" Student : manages
  StudentController --> StudentModel
  StudentController --> MainView
  StudentController --> AddStudentView
  MainView --> StudentController
  AddStudentView --> StudentController
  App --> StudentController
}
@enduml
```

4) 实验结果分析（简短）
- 已实现功能：添加、查看列表、删除、修改、GUI 界面切换与基本校验（学号/姓名非空）。
- 验证点：Model 与 View 解耦，Controller 做中介，易于单元测试 Model 层逻辑。
- 可改进点：增加持久化（文件或数据库）、更严格的输入校验、引入观察者让 Model 主动通知 View 刷新、使用 JavaFX 改进 UI 体验。

（已用项目现有文件实现，PlantUML 源码如上，可生成图片并插入报告；按上述运行步骤运行程序并截取主界面、添加界面、修改界面与删除确认对话框的截图作为实验结果。）