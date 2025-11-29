# Student Registration System

A Java-based console application for managing student registrations using SQLite database.

## Prerequisites

- Java JDK 8 or higher installed
- All required JAR files in the project directory:
  - `sqlite-jdbc-3.45.0.0.jar` (SQLite JDBC driver)
  - `slf4j-api-2.0.9.jar` (SLF4J API)
  - `slf4j-simple-2.0.9.jar` (SLF4J Simple implementation)

## How to Run

### Option 1: Using the Run Scripts (Easiest)

**Windows (Command Prompt):**
```bash
run.bat
```

**Windows (PowerShell):**
```powershell
.\run.ps1
```

### Option 2: Manual Command

**Windows:**
```bash
java -cp ".;sqlite-jdbc-3.45.0.0.jar;slf4j-api-2.0.9.jar;slf4j-simple-2.0.9.jar" StudentRegistrationSystem
```

**Linux/Mac:**
```bash
java -cp ".:sqlite-jdbc-3.45.0.0.jar:slf4j-api-2.0.9.jar:slf4j-simple-2.0.9.jar" StudentRegistrationSystem
```

### Option 3: Compile and Run Separately

1. **Compile the Java file:**
   ```bash
   javac -cp sqlite-jdbc-3.45.0.0.jar;slf4j-api-2.0.9.jar;slf4j-simple-2.0.9.jar StudentRegistrationSystem.java
   ```

2. **Run the application:**
   ```bash
   java -cp ".;sqlite-jdbc-3.45.0.0.jar;slf4j-api-2.0.9.jar;slf4j-simple-2.0.9.jar" StudentRegistrationSystem
   ```

## Features

1. **Register New Student** - Add a new student with name, email, phone, and course
2. **View All Students** - Display all registered students
3. **Search Student by ID** - Find a specific student by their ID
4. **Update Student Information** - Modify student details
5. **Delete Student** - Remove a student from the system
6. **Exit** - Close the application

## Database

The application automatically creates a SQLite database file named `students.db` in the project directory when you first run it.

## Notes

- Email addresses must be in valid format
- Phone numbers must be exactly 10 digits
- Email addresses must be unique (no duplicates allowed)
- The database persists between application runs

