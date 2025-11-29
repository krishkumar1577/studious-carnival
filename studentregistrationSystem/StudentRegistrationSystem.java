// File: StudentRegistrationSystem.java
import java.sql.*;
import java.util.Scanner;

public class StudentRegistrationSystem {
    private static final String DB_URL = "jdbc:sqlite:students.db";
    private static Connection conn = null;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            initializeDatabase();
            System.out.println("===========================================");
            System.out.println("  STUDENT REGISTRATION SYSTEM");
            System.out.println("===========================================\n");
            
            boolean running = true;
            while (running) {
                printMenu();
                int choice = getIntInput("Enter your choice: ");
                
                switch (choice) {
                    case 1:
                        registerStudent();
                        break;
                    case 2:
                        viewAllStudents();
                        break;
                    case 3:
                        searchStudent();
                        break;
                    case 4:
                        updateStudent();
                        break;
                    case 5:
                        deleteStudent();
                        break;
                    case 6:
                        running = false;
                        System.out.println("\nThank you for using Student Registration System!");
                        break;
                    default:
                        System.out.println("\nInvalid choice! Please try again.\n");
                }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }

    private static void initializeDatabase() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
        conn = DriverManager.getConnection(DB_URL);
        String createTable = "CREATE TABLE IF NOT EXISTS students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "phone TEXT NOT NULL," +
                "course TEXT NOT NULL," +
                "registration_date TEXT NOT NULL)";
        
        Statement stmt = conn.createStatement();
        stmt.execute(createTable);
        stmt.close();
        System.out.println("Database initialized successfully!\n");
    }

    private static void printMenu() {
        System.out.println("-------------------------------------------");
        System.out.println("1. Register New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Update Student Information");
        System.out.println("5. Delete Student");
        System.out.println("6. Exit");
        System.out.println("-------------------------------------------");
    }

    private static void registerStudent() {
        System.out.println("\n=== REGISTER NEW STUDENT ===");
        
        String name = getStringInput("Enter Student Name: ");
        String email = getStringInput("Enter Email: ");
        
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format! Registration failed.\n");
            return;
        }
        
        String phone = getStringInput("Enter Phone Number: ");
        if (!isValidPhone(phone)) {
            System.out.println("Invalid phone number! Must be 10 digits. Registration failed.\n");
            return;
        }
        
        System.out.println("\nAvailable Courses:");
        System.out.println("1. Computer Science");
        System.out.println("2. Business Administration");
        System.out.println("3. Engineering");
        System.out.println("4. Arts");
        System.out.println("5. Medicine");
        
        int courseChoice = getIntInput("Select Course (1-5): ");
        String course = getCourse(courseChoice);
        
        if (course == null) {
            System.out.println("Invalid course selection! Registration failed.\n");
            return;
        }
        
        try {
            String sql = "INSERT INTO students (name, email, phone, course, registration_date) VALUES (?, ?, ?, ?, datetime('now'))";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, course);
            
            pstmt.executeUpdate();
            pstmt.close();
            
            System.out.println("\n✓ Student registered successfully!\n");
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                System.out.println("\nError: Email already exists in the system!\n");
            } else {
                System.out.println("\nError during registration: " + e.getMessage() + "\n");
            }
        }
    }

    private static void viewAllStudents() {
        System.out.println("\n=== ALL REGISTERED STUDENTS ===\n");
        
        try {
            String sql = "SELECT * FROM students ORDER BY id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                System.out.println("-------------------------------------------");
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Course: " + rs.getString("course"));
                System.out.println("Registration Date: " + rs.getString("registration_date"));
            }
            
            if (!hasRecords) {
                System.out.println("No students registered yet.");
            }
            
            System.out.println("-------------------------------------------\n");
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error retrieving students: " + e.getMessage() + "\n");
        }
    }

    private static void searchStudent() {
        System.out.println("\n=== SEARCH STUDENT ===");
        int id = getIntInput("Enter Student ID: ");
        
        try {
            String sql = "SELECT * FROM students WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n-------------------------------------------");
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Course: " + rs.getString("course"));
                System.out.println("Registration Date: " + rs.getString("registration_date"));
                System.out.println("-------------------------------------------\n");
            } else {
                System.out.println("\nStudent with ID " + id + " not found.\n");
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error searching student: " + e.getMessage() + "\n");
        }
    }

    private static void updateStudent() {
        System.out.println("\n=== UPDATE STUDENT INFORMATION ===");
        int id = getIntInput("Enter Student ID to update: ");
        
        try {
            String checkSql = "SELECT * FROM students WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                System.out.println("\nStudent with ID " + id + " not found.\n");
                rs.close();
                checkStmt.close();
                return;
            }
            
            System.out.println("\nCurrent Information:");
            System.out.println("Name: " + rs.getString("name"));
            System.out.println("Phone: " + rs.getString("phone"));
            System.out.println("Course: " + rs.getString("course"));
            rs.close();
            checkStmt.close();
            
            System.out.println("\nEnter new information (press Enter to keep current):");
            scanner.nextLine(); // Clear buffer
            
            System.out.print("New Name: ");
            String name = scanner.nextLine().trim();
            
            System.out.print("New Phone: ");
            String phone = scanner.nextLine().trim();
            
            if (!phone.isEmpty() && !isValidPhone(phone)) {
                System.out.println("Invalid phone number! Update cancelled.\n");
                return;
            }
            
            System.out.println("\nAvailable Courses:");
            System.out.println("1. Computer Science");
            System.out.println("2. Business Administration");
            System.out.println("3. Engineering");
            System.out.println("4. Arts");
            System.out.println("5. Medicine");
            System.out.print("Select Course (1-5, or 0 to keep current): ");
            
            String courseInput = scanner.nextLine().trim();
            String course = null;
            if (!courseInput.isEmpty() && !courseInput.equals("0")) {
                course = getCourse(Integer.parseInt(courseInput));
            }
            
            StringBuilder updateSql = new StringBuilder("UPDATE students SET ");
            boolean hasUpdate = false;
            
            if (!name.isEmpty()) {
                updateSql.append("name = ?");
                hasUpdate = true;
            }
            if (!phone.isEmpty()) {
                if (hasUpdate) updateSql.append(", ");
                updateSql.append("phone = ?");
                hasUpdate = true;
            }
            if (course != null) {
                if (hasUpdate) updateSql.append(", ");
                updateSql.append("course = ?");
                hasUpdate = true;
            }
            
            if (!hasUpdate) {
                System.out.println("\nNo changes made.\n");
                return;
            }
            
            updateSql.append(" WHERE id = ?");
            
            PreparedStatement pstmt = conn.prepareStatement(updateSql.toString());
            int paramIndex = 1;
            
            if (!name.isEmpty()) pstmt.setString(paramIndex++, name);
            if (!phone.isEmpty()) pstmt.setString(paramIndex++, phone);
            if (course != null) pstmt.setString(paramIndex++, course);
            pstmt.setInt(paramIndex, id);
            
            pstmt.executeUpdate();
            pstmt.close();
            
            System.out.println("\n✓ Student information updated successfully!\n");
        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage() + "\n");
        }
    }

    private static void deleteStudent() {
        System.out.println("\n=== DELETE STUDENT ===");
        int id = getIntInput("Enter Student ID to delete: ");
        
        System.out.print("Are you sure you want to delete this student? (yes/no): ");
        scanner.nextLine(); // Clear buffer
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (!confirm.equals("yes")) {
            System.out.println("\nDeletion cancelled.\n");
            return;
        }
        
        try {
            String sql = "DELETE FROM students WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            
            if (rowsAffected > 0) {
                System.out.println("\n✓ Student deleted successfully!\n");
            } else {
                System.out.println("\nStudent with ID " + id + " not found.\n");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage() + "\n");
        }
    }

    private static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private static boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    private static String getCourse(int choice) {
        switch (choice) {
            case 1: return "Computer Science";
            case 2: return "Business Administration";
            case 3: return "Engineering";
            case 4: return "Arts";
            case 5: return "Medicine";
            default: return null;
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.next();
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static void closeConnection() {
        try {
            if (conn != null) {
                conn.close();
            }
            scanner.close();
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}