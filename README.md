# Medicine Reminder System 

##  Overview
A simple **Java Swing + MySQL** desktop app to set medicine reminders.  
It saves reminders in a database and shows a pop-up notification at the scheduled time.  

##  Features
- Add medicine & reminder time (HH:MM:SS)  
- Store reminders in **MySQL**  
- Show reminders in a table  
- Pop-up alert at reminder time  

## 🛠️ Tech Stack
- Java (JDK 23), NetBeans 23  
- MySQL (XAMPP), JDBC  
- Java Swing (GUI)  

## 🗄 Database Setup
```sql
CREATE DATABASE reminder_db;

CREATE TABLE reminders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medicine_name VARCHAR(100) NOT NULL,
    reminder_time TIME NOT NULL
);
```

Update `DBConnection.java`:
```java
String url = "jdbc:mysql://localhost:3306/reminder_db";
String user = "root";
String password = "";
```

## ▶ Run
1. Start MySQL in XAMPP  
2. Import SQL  
3. Open project in NetBeans  
4. Run `ReminderUI.java`  

## 👨‍💻 Author
Developed by **Papon Sen**
