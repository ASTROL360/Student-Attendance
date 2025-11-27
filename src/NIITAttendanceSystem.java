import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NIITAttendanceSystem extends JFrame {

    private JLabel dateTimeLabel;
    private JTextField nameField;
    // private JTextField courseField; // REMOVE THIS LINE (or comment it out)
    private JComboBox<String> courseComboBox; // NEW: Declare JComboBox
    private JButton signInButton;
    private JButton signOutButton;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private DatabaseHandler dbHandler;

    // Define the courses here
    private static final String[] NIIT_COURSES = {
            "MMS",
            "Cybersecurity",
            "Networking",
            "Python",
            "JAVA",
            "PHP"
    };

    public NIITAttendanceSystem() {
        super("NIIT Student Attendance System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(null);
        setResizable(false);

        dbHandler = new DatabaseHandler();

        initComponents();
        updateDateTimeLabel();
        loadAttendanceRecords();
    }

    private void initComponents() {
        // --- Date/Time Label ---
        dateTimeLabel = new JLabel("time");
        dateTimeLabel.setBounds(10, 5, 300, 25);
        dateTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        add(dateTimeLabel);

        // --- Name Label and Field ---
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 40, 80, 25);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(120, 40, 200, 25);
        add(nameField);

        // --- Course Label and ComboBox (NEW) ---
        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setBounds(30, 75, 80, 25);
        courseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(courseLabel);

        // Initialize the JComboBox with the course array
        courseComboBox = new JComboBox<>(NIIT_COURSES);
        courseComboBox.setBounds(120, 75, 200, 25); // Same bounds as the old text field
        courseComboBox.setSelectedIndex(-1); // Optionally start with no selection
        add(courseComboBox);

        // --- Sign In Button ---
        signInButton = new JButton("Sign In...");
        signInButton.setBounds(120, 120, 100, 30);
        signInButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSignIn();
            }
        });
        add(signInButton);

        // --- Sign Out Button ---
        signOutButton = new JButton("Sign Out...");
        signOutButton.setBounds(230, 120, 100, 30);
        signOutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signOutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSignOut();
            }
        });
        add(signOutButton);

        // --- Attendance Table ---
        String[] columnNames = {"ID", "Name", "Course", "Sign In Time", "Sign Out Time"};
        tableModel = new DefaultTableModel(columnNames, 0);
        attendanceTable = new JTable(tableModel);
        attendanceTable.setFillsViewportHeight(true);
        attendanceTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        attendanceTable.setRowHeight(20);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBounds(30, 170, 740, 380);
        add(scrollPane);
    }

    private void updateDateTimeLabel() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = now.format(formatter);
        dateTimeLabel.setText("Current Time: " + formattedDateTime);
    }

    // Handles the Sign In button click
    private void handleSignIn() {
        String name = nameField.getText().trim();
        // NEW: Get selected item from JComboBox
        String course = (String) courseComboBox.getSelectedItem();

        if (name.isEmpty()) { // Only check name now, course is selected from dropdown
            JOptionPane.showMessageDialog(this, "Please enter student's Name.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (course == null || course.isEmpty()) { // Check if a course was actually selected
            JOptionPane.showMessageDialog(this, "Please select a Course.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }


        if (dbHandler.signInStudent(name, course)) {
            JOptionPane.showMessageDialog(this, "Student " + name + " signed in successfully for " + course + "!", "Sign In Success", JOptionPane.INFORMATION_MESSAGE);
            nameField.setText("");
            courseComboBox.setSelectedIndex(-1); // Reset ComboBox to no selection
            loadAttendanceRecords();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to sign in student " + name + " for " + course + ".", "Sign In Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Handles the Sign Out button click
    private void handleSignOut() {
        String name = nameField.getText().trim();
        // NEW: Get selected item from JComboBox
        String course = (String) courseComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter student's Name to sign out.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (course == null || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a Course to sign out.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }


        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out " + name + " from " + course + "?", "Confirm Sign Out", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dbHandler.signOutStudent(name, course)) {
                JOptionPane.showMessageDialog(this, "Student " + name + " signed out successfully from " + course + "!", "Sign Out Success", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                courseComboBox.setSelectedIndex(-1); // Reset ComboBox
                loadAttendanceRecords();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to sign out " + name + " from " + course + ".\n(Student not found or already signed out for this course)", "Sign Out Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Loads all attendance records from the database and populates the JTable
    private void loadAttendanceRecords() {
        tableModel.setRowCount(0);
        List<String[]> records = dbHandler.getAllAttendanceRecords();
        for (String[] record : records) {
            tableModel.addRow(record);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                NIITAttendanceSystem frame = new NIITAttendanceSystem();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
   });
}
}
