// DatabaseHandler.java

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {

    // Database connection details
    private static final String  DB_URL = "jdbc:mysql://localhost:3306/niit_attendance_db" ;
    private static final String DB_USER = "root"; // Default XAMPP MySQL username
    private static final String DB_PASSWORD = ""; // Default XAMPP MySQL password (empty)

    // Constructor (optional, but good practice)
    public DatabaseHandler() {
        // You can add a check here to ensure driver is loaded, though it's often automatic
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver registered!");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: MySQL JDBC Driver not found.");
            e.printStackTrace();
        }
    }

    // Method to get a database connection
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Records a student sign-in event.
     * The signin_datetime is automatically handled by the database (CURRENT_TIMESTAMP default).
     *
     * @param name The name of the student.
     * @param course The course of the student.
     * @return true if sign-in was successful, false otherwise.
     */
    public boolean signInStudent(String name, String course) {
        // SQL query to insert a new student attendance record.
        // We only provide name and course. signin_datetime uses its DEFAULT (CURRENT_TIMESTAMP).
        // signout_datetime will be NULL initially.
        String sql = "INSERT INTO students (name, course) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, course);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Returns true if at least one row was inserted
        } catch (SQLException e) {
            System.err.println("Database error during sign-in for " + name + " in " + course + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Records a student sign-out event by updating the latest active attendance record.
     *
     * @param name The name of the student.
     * @param course The course of the student.
     * @return true if sign-out was successful (record updated), false otherwise.
     */
    public boolean signOutStudent(String name, String course) {
        // SQL query to update the signout_datetime for the most recent
        // and currently unsigned-out entry for the given student and course.
        String sql = "UPDATE students SET signout_datetime = ? " +
                "WHERE name = ? AND course = ? AND signout_datetime IS NULL " + // Only update if not already signed out
                "ORDER BY signin_datetime DESC LIMIT 1"; // Get the latest sign-in record

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set the current time for signout
            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(2, name);
            pstmt.setString(3, course);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Returns true if a record was updated
        } catch (SQLException e) {
            System.err.println("Database error during sign-out for " + name + " in " + course + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Fetches all attendance records from the database.
     *
     * @return A List of String arrays, where each array represents a row (id, name, course, signin_datetime, signout_datetime).
     */
    public List<String[]> getAllAttendanceRecords() {
        List<String[]> records = new ArrayList<>();
        // Select all columns including the datetime fields
        String sql = "SELECT id, name, course, signin_datetime, signout_datetime FROM students ORDER BY signin_datetime DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String name = rs.getString("name");
                String course = rs.getString("course");

                // Handle signin_datetime
                Timestamp signinTs = rs.getTimestamp("signin_datetime");
                String signinDateTime = (signinTs != null) ?
                        signinTs.toLocalDateTime().format(formatter) : "N/A";

                // Handle signout_datetime (can be NULL)
                Timestamp signoutTs = rs.getTimestamp("signout_datetime");
                String signoutDateTime = (signoutTs != null) ?
                        signoutTs.toLocalDateTime().format(formatter) : "N/A";

                records.add(new String[]{id, name, course, signinDateTime, signoutDateTime});
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving attendance records: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

}
