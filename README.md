# Student Feedback Collection System

A desktop application built with **Java Swing**, **JDBC**, and **MySQL** featuring a modern blue-and-white sidebar dashboard, administrator login, dynamic student feedback submission, and complete CRUD operations across `feedback_forms`, `questions`, and `responses`.

## Project Folder Structure

```text
Student feedback/
├── config/
│   └── db.properties                  # MySQL JDBC URL, username, password, driver
├── database/
│   └── schema.sql                     # MySQL database, tables, FKs, and default admin
├── lib/
│   └── mysql-connector-j-8.4.0.jar    # MySQL Connector/J JDBC driver
├── out/                               # Compiled .class files
├── src/
│   └── com/feedback/
│       ├── Main.java                  # Application entry point
│       ├── dao/
│       │   ├── AdminDAO.java          # Admin authentication DAO (PreparedStatement)
│       │   ├── FeedbackFormDAO.java   # CRUD + Search for feedback_forms
│       │   ├── QuestionDAO.java       # CRUD + Search for questions
│       │   └── ResponseDAO.java       # CRUD + Batch submit + Dashboard stats
│       ├── model/
│       │   ├── Admin.java
│       │   ├── DashboardStats.java
│       │   ├── FeedbackForm.java
│       │   ├── Question.java
│       │   └── Response.java
│       ├── ui/
│       │   ├── AdminDashboardFrame.java
│       │   ├── DBSettingsDialog.java
│       │   ├── FeedbackFormsPanel.java
│       │   ├── LoginFrame.java
│       │   ├── OverviewPanel.java
│       │   ├── QuestionsPanel.java
│       │   ├── ResponsesPanel.java
│       │   └── StudentFeedbackPanel.java
│       └── util/
│           ├── DBConnection.java
│           ├── Theme.java
│           └── ValidationUtil.java
└── run.bat                            # Windows compile & launch script
```

## Setup & Running

1. **Create the MySQL Database & Tables**
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   Default admin credentials seeded by `schema.sql`:
   - **Username:** `admin`
   - **Password:** `admin123`

2. **Configure MySQL Credentials**
   Update `config/db.properties` (or click **DB Settings** directly on the Login screen):
   ```properties
   db.url=jdbc:mysql://localhost:3306/student_feedback_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=your_mysql_password
   db.driver=com.mysql.cj.jdbc.Driver
   ```

3. **Compile & Run**
   ```powershell
   # Compile
   $files = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
   javac -cp "lib\*" -d out $files

   # Run
   java -cp "out;lib\*" com.feedback.Main
   ```
   Or double-click / execute `run.bat`.
