package Dao;

import java.sql.*;
import java.util.List;

public class StudentDao {

    private Connection connection;
    private PreparedStatement insertStmt;
    private PreparedStatement updateStmt;
    private PreparedStatement selectStmt;
    private PreparedStatement selectPagedStmt;
    private PreparedStatement countStmt;
    private PreparedStatement selectSummaryStmt;

    public StudentDao(Connection connection) throws SQLException {
        this.connection = connection;
        initializePreparedStatements();
    }

    private void initializePreparedStatements() throws SQLException {
        String insertQuery = "INSERT INTO students(name,email,phone,dob,gender,course) VALUES (?,?,?,?,?,?)";
        String selectQuery = "SELECT * FROM students";
        String updateQuery = "UPDATE students SET phone=? WHERE course=?";
        String selectPagedQuery = "SELECT * from STUDENTS LIMIT ? OFFSET ?";
        String selectSummaryQuery = "SELECT id,name,course FROM STUDENTS LIMIT ? OFFSET ?";
        String countQuery = "SELECT count(*) FROM STUDENTS";

        insertStmt = connection.prepareStatement(insertQuery);
        updateStmt = connection.prepareStatement(updateQuery);
        selectStmt = connection.prepareStatement(selectQuery, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
        selectPagedStmt = connection.prepareStatement(selectPagedQuery);
        countStmt = connection.prepareStatement(countQuery);
        selectSummaryStmt = connection.prepareStatement(selectSummaryQuery);

        selectStmt.setFetchSize(1000);
    }

    public int insertStudent(String name, String email, String phone, String dob,
                             String gender, String course) throws SQLException {
        insertStmt.setString(1, name);
        insertStmt.setString(2, email);
        insertStmt.setString(3, phone);
        insertStmt.setDate(4, Date.valueOf(dob));
        insertStmt.setObject(5, gender, Types.OTHER);
        insertStmt.setString(6, course);

        return insertStmt.executeUpdate();
    }

    public void viewAllStudentsStreaming() throws SQLException {
        try (ResultSet result = selectStmt.executeQuery()) {
            ResultSetMetaData metaData = result.getMetaData();
            int columnCount = metaData.getColumnCount();
            int recordCount = 0;

            while (result.next()) {
                recordCount++;
                System.out.println("--- Student Record #" + recordCount + " ---");
                for (int i = 1; i < columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    String columnValue = result.getString(i);
                    System.out.println(columnName + ": " + columnValue);
                }
                System.out.println();

                if (recordCount % 50 == 0) {
                    System.out.println("--- Displayed " + recordCount + " records so far ---");
                }
            }
            System.out.println("Total records displayed: " + recordCount);
        }
    }

    public void viewStudentsPaged(int pageNumber, int pageSize) throws SQLException {
        int offset = (pageNumber - 1) * pageSize;
        selectPagedStmt.setInt(1, pageSize);
        selectPagedStmt.setInt(2, offset);
        try (ResultSet result = selectPagedStmt.executeQuery()) {
            ResultSetMetaData metaData = result.getMetaData();
            int coulmnCount = metaData.getColumnCount();
            int recordCount = 0;
            System.out.println("=== Page " + pageNumber + " (Records " + (offset + 1) + " - " + (offset + pageSize) + ") ===");

            while (result.next()) {
                recordCount++;
                System.out.println("--- Student Record ---");
                for (int i = 1; i <= coulmnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    String columnValue = result.getString(i);
                    System.out.println(columnName + ": " + columnValue);
                }
                System.out.println();
            }
            if (recordCount == 0) {
                System.out.println("No records found on this page.");
            } else {
                System.out.println("Displayed " + recordCount + " records on this page.");
            }
        }
    }

    public void viewStudentsSummary(int pageNumber, int pageSize) throws SQLException {
        int offSet = (pageNumber - 1) * pageSize;
        selectSummaryStmt.setInt(1, pageSize);
        selectSummaryStmt.setInt(2, offSet);
        try (ResultSet result = selectSummaryStmt.executeQuery()) {
            System.out.println("=== Students Summary - Page " + pageNumber + " ===");
            System.out.printf("%-5s %-20s %-20s%n", "ID", "Name", "Course");
            System.out.println("----------------------------------------");

            int recordCount = 0;
            while (result.next()) {
                recordCount++;
                System.out.printf("%-5s %-20s %-20s%n",
                        result.getString("id"),
                        result.getString("name"),
                        result.getString("course")
                );
            }
            if (recordCount == 0) {
                System.out.println("No records found.");
            } else {
                System.out.println("\nDisplayed " + recordCount + " records.");
            }
        }
    }

    public int getTotalStudentCount() throws SQLException {
        try (ResultSet result = countStmt.executeQuery()) {
            if (result.next()) {
                return result.getInt(1);
            }
            return 0;
        }
    }

    public int[] insertStudentsBatch(List<String[]> students) throws SQLException {
        try {
            connection.setAutoCommit(false);

            for (String[] student : students) {
                insertStmt.setString(1, student[0]); // name
                insertStmt.setString(2, student[1]); // email
                insertStmt.setString(3, student[2]); // phone
                insertStmt.setDate(4, Date.valueOf(student[3])); // dob
                insertStmt.setObject(5, student[4], Types.OTHER); // gender
                insertStmt.setString(6, student[5]); // course
                insertStmt.addBatch();
            }
            int[] results = insertStmt.executeBatch();
            connection.commit();
            return results;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public int updateStudentPhone(String newPhone, String course) throws SQLException {
        updateStmt.setString(1, newPhone);
        updateStmt.setString(2, course);

        return updateStmt.executeUpdate();
    }

    public void close() throws SQLException {
        closeStatement(insertStmt);
        closeStatement(selectStmt);
        closeStatement(selectPagedStmt);
        closeStatement(countStmt);
        closeStatement(selectSummaryStmt);
        closeStatement(updateStmt);
    }

    private void closeStatement(PreparedStatement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }
}
