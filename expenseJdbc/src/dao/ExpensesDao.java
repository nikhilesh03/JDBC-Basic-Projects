package dao;

import config.DataSource;

import javax.xml.transform.Result;
import java.sql.*;
import java.util.List;

public class ExpensesDao {

    private static Connection connection;
    private static PreparedStatement countStmt;

    public ExpensesDao(Connection connection) throws SQLException {
        this.connection = connection;
        initializePreparedStatements();
    }

    private void initializePreparedStatements() throws SQLException {
        String countQuery = "select count(*) from expense";
        countStmt = connection.prepareStatement(countQuery);
    }

    //creating preparedstatments for the purpose of thread safe operations
    public void viewExpensePaged(int pageNumber, int pageSize) throws SQLException {
        int offSet = (pageNumber - 1) * pageSize;
        String selectQueryPage = "select * from expense limit ? offset ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectQueryPage)) {
            stmt.setInt(1, pageSize);
            stmt.setInt(2, offSet);
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int columnCount = rsmd.getColumnCount();
                int recordCount = 0;
                System.out.println("=== Page " + pageNumber + " (Records " + (offSet + 1) + " - " + (offSet + pageSize) + ") ===");

                while (rs.next()) {
                    recordCount++;
                    System.out.println("--- Expense Record ---");
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = rsmd.getColumnName(i);
                        String columnValue = rs.getString(i);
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
    }

    public void insertExpensesInBatch(List<Expense> expenses) throws SQLException {
        String insertQuery = "insert into expense(description, amount, expense_date, category) values(?,?,?,?)";

        try (PreparedStatement stmt = connection.prepareStatement(insertQuery)) {
            connection.setAutoCommit(false);

            for (Expense expense : expenses) {
                stmt.setString(1, expense.getDescription());
                stmt.setBigDecimal(2, expense.getAmount());
                stmt.setDate(3, expense.getDate());
                stmt.setString(4, expense.getCategory());
                stmt.addBatch();
            }

            stmt.executeBatch();
            connection.commit();
        } finally {
            connection.setAutoCommit(true);
        }
    }


    public int getTotalExpenseCount() throws SQLException {
        try (ResultSet rs = countStmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
