# Student Feedback Collection System

A desktop application built with **Java Swing**, **JDBC**, and **MySQL** featuring a blue-and-white sidebar Admin Dashboard, a separate Student Login portal accessed via shared Form Links, dynamic semester selection (Sem 1–7), and permanent MySQL storage.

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
├── resources/
│   └── feedback-banner.jpg            # Login screen illustration
├── src/
│   └── com/feedback/
│       ├── Main.java                  # Application entry point
│       ├── dao/
│       │   ├── AdminDAO.java          # Admin authentication DAO (PreparedStatement)
│       │   ├── FeedbackFormDAO.java   # CRUD, Search & Form Link lookup for feedback_forms
│       │   ├── QuestionDAO.java       # CRUD & Search for questions
│       │   └── ResponseDAO.java       # Batch submit, View, Search & Delete for responses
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
│       │   ├── StudentFeedbackPanel.java
│       │   └── StudentPortalFrame.java
│       └── util/
│           ├── DBConnection.java
│           ├── Theme.java
│           └── ValidationUtil.java
└── run.bat                            # Windows compile & launch script
```

## Setup and Running

1. **Create the MySQL Database and Tables**

   In PowerShell:

   ```powershell
   Get-Content "database\schema.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
   ```

   Default admin credentials seeded by `schema.sql`:
   - **Username:** `admin`
   - **Password:** `admin123`

2. **Configure MySQL Credentials**

   Update `config/db.properties` (or click **DB Settings** on the Login screen):

   ```properties
   db.url=jdbc:mysql://localhost:3306/student_feedback_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=your_mysql_password
   db.driver=com.mysql.cj.jdbc.Driver
   ```

3. **Compile and Run**

   Double-click or execute `run.bat`, or run in PowerShell:

   ```powershell
   $files = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
   javac -encoding UTF-8 -cp "lib\*" -d out $files
   java -cp "out;lib\*" com.feedback.Main
   ```
