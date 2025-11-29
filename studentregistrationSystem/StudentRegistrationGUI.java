import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class StudentRegistrationGUI extends JFrame {
    private static final String DB_URL = "jdbc:sqlite:students.db";
    private Connection conn;
    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, phoneField;
    private JComboBox<String> courseCombo;
    private JButton addButton, updateButton, deleteButton, refreshButton, searchButton;
    private JTextField searchField;

    public StudentRegistrationGUI() {
        initializeGUI();
        initializeDatabase();
        loadStudents();
    }

    private void initializeGUI() {
        setTitle("Student Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create main panels
        JPanel topPanel = createTopPanel();
        JPanel centerPanel = createCenterPanel();
        JPanel bottomPanel = createBottomPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Student Registration System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search by ID:"));
        searchField = new JTextField(10);
        searchPanel.add(searchField);
        searchButton = new JButton("Search");
        searchPanel.add(searchButton);
        
        panel.add(searchPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Input form panel
        JPanel formPanel = createFormPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, tablePanel);
        splitPane.setDividerLocation(350);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        emailField = new JTextField(20);
        panel.add(emailField, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        phoneField = new JTextField(20);
        panel.add(phoneField, gbc);

        // Course
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        courseCombo = new JComboBox<>(new String[]{
            "Computer Science", "Business Administration", "Engineering", "Arts", "Medicine"
        });
        panel.add(courseCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        
        addButton.setBackground(new Color(0, 153, 76));
        addButton.setForeground(Color.WHITE);
        updateButton.setBackground(new Color(255, 153, 0));
        updateButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(204, 0, 0));
        deleteButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(buttonPanel, gbc);

        // Add action listeners
        addActionListeners();

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registered Students"));

        // Create table
        String[] columns = {"ID", "Name", "Email", "Phone", "Course", "Registration Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentsTable = new JTable(tableModel);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadStudents());
        panel.add(refreshButton);

        JLabel statusLabel = new JLabel("Ready");
        panel.add(statusLabel);

        return panel;
    }

    private void addActionListeners() {
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        searchButton.addActionListener(e -> searchStudent());

        // Enter key listener for search
        searchField.addActionListener(e -> searchStudent());
    }

    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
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
            
            JOptionPane.showMessageDialog(this, "Database initialized successfully!", 
                    "Database", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error initializing database: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudents() {
        try {
            tableModel.setRowCount(0);
            String sql = "SELECT * FROM students ORDER BY id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("email"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("course"));
                row.add(rs.getString("registration_date"));
                tableModel.addRow(row);
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedStudent() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow >= 0) {
            nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            emailField.setText((String) tableModel.getValueAt(selectedRow, 2));
            phoneField.setText((String) tableModel.getValueAt(selectedRow, 3));
            courseCombo.setSelectedItem((String) tableModel.getValueAt(selectedRow, 4));
        }
    }

    private void addStudent() {
        if (!validateInput()) return;

        try {
            String sql = "INSERT INTO students (name, email, phone, course, registration_date) VALUES (?, ?, ?, ?, datetime('now'))";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, emailField.getText().trim());
            pstmt.setString(3, phoneField.getText().trim());
            pstmt.setString(4, (String) courseCombo.getSelectedItem());

            pstmt.executeUpdate();
            pstmt.close();

            JOptionPane.showMessageDialog(this, "Student added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadStudents();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(this, "Email already exists in the system!", 
                        "Duplicate Email", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error adding student: " + e.getMessage(), 
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateStudent() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to update.", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInput()) return;

        int id = (Integer) tableModel.getValueAt(selectedRow, 0);

        try {
            String sql = "UPDATE students SET name=?, phone=?, course=? WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, phoneField.getText().trim());
            pstmt.setString(3, (String) courseCombo.getSelectedItem());
            pstmt.setInt(4, id);

            pstmt.executeUpdate();
            pstmt.close();

            JOptionPane.showMessageDialog(this, "Student updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadStudents();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete this student?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (Integer) tableModel.getValueAt(selectedRow, 0);

            try {
                String sql = "DELETE FROM students WHERE id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);

                pstmt.executeUpdate();
                pstmt.close();

                JOptionPane.showMessageDialog(this, "Student deleted successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadStudents();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage(), 
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchStudent() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadStudents();
            return;
        }

        try {
            int id = Integer.parseInt(searchText);
            tableModel.setRowCount(0);

            String sql = "SELECT * FROM students WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("email"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("course"));
                row.add(rs.getString("registration_date"));
                tableModel.addRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Student with ID " + id + " not found.", 
                        "Not Found", JOptionPane.INFORMATION_MESSAGE);
                loadStudents();
            }

            rs.close();
            pstmt.close();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid ID number.", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching student: " + e.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInput() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", 
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", 
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 10-digit phone number.", 
                    "Invalid Phone", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseCombo.setSelectedIndex(0);
        searchField.setText("");
        studentsTable.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            // Use default look and feel
        }

        SwingUtilities.invokeLater(() -> {
            new StudentRegistrationGUI().setVisible(true);
        });
    }
}