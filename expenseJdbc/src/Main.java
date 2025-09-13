import config.DataSource;
import dao.Expense;
import dao.ExpensesDao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final int DEFAULT_PAGE_SIZE = 5;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        try (Connection connection = DataSource.getConnection()) {
            ExpensesDao expensesDao = new ExpensesDao(connection);
            while (true) {
                displayMenu();
                int choice = in.nextInt();
                switch (choice) {
                    case 1:
                        viewWithPagination(in, expensesDao);
                        break;
                    case 2:
                        insertExpenseInBatch(in, expensesDao);
                        break;
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void displayMenu() {
        System.out.println("\n=== Expense Management System ===");
        System.out.println("1. View Expense with pagination");
        System.out.println("2. Insert Expense in batches");
    }

    private static void viewWithPagination(Scanner in, ExpensesDao expensesDao) throws SQLException {
        int totalExpenses = expensesDao.getTotalExpenseCount();

        System.out.print("Enter page size(number of records to displayed) (default " + DEFAULT_PAGE_SIZE + "): ");
        int pageSize = in.nextInt();
        if (pageSize <= 0) {
            pageSize = DEFAULT_PAGE_SIZE;
        }

        int totalPages = (int) Math.ceil((double) totalExpenses / pageSize);

        System.out.println("\nTotal Expenses: " + totalExpenses);
        System.out.println("Total pages: " + totalPages + " (Page size: " + pageSize + ")");

        if (totalExpenses == 0) {
            System.out.println("No Expense Found");
            return;
        }

        System.out.print("Enter page number (1-" + totalPages + "): ");
        int pageNumber = in.nextInt();
        if (pageNumber < 1 || pageNumber > totalPages) {
            System.out.println("Invalid page number.");
            return;
        }

        expensesDao.viewExpensePaged(pageNumber, pageSize);

        System.out.print("View another Page (y/n): ");
        in.nextLine();
        String response = in.nextLine();
        if (response.toLowerCase().startsWith("y")) {
            viewWithPagination(in, expensesDao);
        }
    }

    private static void insertExpenseInBatch(Scanner in, ExpensesDao expensesDao) throws SQLException {
        List<Expense> expenseList = new ArrayList<>();
        while (true) {
            System.out.println("Enter description:");
            in.nextLine();
            String description = in.nextLine();

            System.out.println("Enter amount:");
            BigDecimal amount = in.nextBigDecimal();

            System.out.print("Enter date (yyyy-mm-dd): ");
            String dateStr = in.next();
            Date date = Date.valueOf(dateStr);

            System.out.print("Enter category: ");
            in.nextLine();
            String category = in.nextLine();

            Expense expense = new Expense(description, amount, date, category);
            expenseList.add(expense);
            System.out.print("Add another expense? (y/n): ");
            String choice = in.nextLine();
            if (!choice.equalsIgnoreCase("y")) {
                break;
            }
        }

        expensesDao.insertExpensesInBatch(expenseList);
        System.out.println(expenseList.size() + " expenses inserted successfully!");
    }
}