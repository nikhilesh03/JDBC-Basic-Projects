import Dao.StudentDao;
import config.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final int DEFAULT_PAGE_SIZE = 20;

    public static void main(String[] args) throws SQLException {
        Scanner in = new Scanner(System.in);

        try (Connection conn = DataSource.getConnection()) {
            StudentDao dao = new StudentDao(conn);
            while (true) {
                displayMenu();
                int choice = in.nextInt();
                switch (choice) {
                    case 1:
                        in.nextLine();
                        insertStudent(in, dao);
                        break;
                    case 2:
                        viewStudentsMenu(in, dao);
                        break;
                    case 3:
                        updateStudent(dao);
                        break;
                    case 4:
                        batchInsertDemo(dao);
                        break;
                    case 5:
                        showStudentCount(dao);
                        break;
                    default:
                        dao.close();
                        System.out.println("Application closed.");
                        return;
                }
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n=== Student Management System ===");
        System.out.println("1. Insert Student");
        System.out.println("2. View Students (Multiple Options)");
        System.out.println("3. Update Student");
        System.out.println("4. Batch Insert Demo");
        System.out.println("5. Show Total Student Count");
        System.out.println("Any other number to exit");
        System.out.print("Choose an option: ");
    }

    private static void viewStudentsMenu(Scanner in, StudentDao dao) throws SQLException {
        System.out.println("\n=== View Options ===");
        System.out.println("1. Stream All Students (Memory Optimized)");
        System.out.println("2. View Students with Pagination");
        System.out.println("3. View Summary Only");
        System.out.print("Choose view option: ");

        int viewChoice = in.nextInt();

        switch (viewChoice) {
            case 1:
                System.out.println("Streaming all students (optimized for memory)...");
                dao.viewAllStudentsStreaming();
                break;
            case 2:
                viewWithPagination(in, dao);
                break;
            case 3:
                viewSummaryWithPagination(in, dao);
                break;
            default:
                System.out.println("Invalid option, returning to main menu.");
        }
    }

    private static void viewWithPagination(Scanner in, StudentDao dao) throws SQLException {
        int totalStudents = dao.getTotalStudentCount();
        int totalPages = (int) Math.ceil((double) totalStudents / DEFAULT_PAGE_SIZE);
        System.out.println("\nTotal students: " + totalStudents);
        System.out.println("Total pages: " + totalPages + " (Page size: " + DEFAULT_PAGE_SIZE + ")");

        if (totalStudents == 0) {
            System.out.println("No students found.");
            return;
        }

        System.out.print("Enter page number (1-" + totalPages + "): ");
        int pageNumber = in.nextInt();
        if (pageNumber < 1 || pageNumber > totalPages) {
            System.out.println("Invalid page number.");
            return;
        }
        dao.viewStudentsPaged(pageNumber, DEFAULT_PAGE_SIZE);

        System.out.print("View another page? (y/n): ");
        in.nextLine();
        String response = in.nextLine();
        if (response.toLowerCase().startsWith("y")) {
            viewWithPagination(in, dao);
        }
    }

    private static void viewSummaryWithPagination(Scanner in, StudentDao dao) throws SQLException {
        int totalStudents = dao.getTotalStudentCount();
        int totalPages = (int) Math.ceil((double) totalStudents / DEFAULT_PAGE_SIZE);

        System.out.println("\nTotal students: " + totalStudents);
        System.out.println("Total pages: " + totalPages + " (Page size: " + DEFAULT_PAGE_SIZE + ")");

        if (totalStudents == 0) {
            System.out.println("No students found.");
            return;
        }

        System.out.print("Enter page number (1-" + totalPages + "): ");
        int pageNumber = in.nextInt();
        if (pageNumber < 1 || pageNumber > totalPages) {
            System.out.println("Invalid page number.");
            return;
        }

        dao.viewStudentsSummary(pageNumber, DEFAULT_PAGE_SIZE);
    }

    static void insertStudent(Scanner in, StudentDao dao) {
        System.out.println("enter comma seperated list");
        String inputs = in.nextLine();
        String[] parts = inputs.split(",");
        if (parts.length != 6)
            return;
        try {
            int result = dao.insertStudent(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                    parts[3].trim(), parts[4].trim(), parts[5].trim());
            System.out.println("Inserted " + result + " student(s)");
        } catch (Exception e) {
            System.out.println("Error inserting student: " + e.getMessage());
        }
    }

    static void updateStudent(StudentDao dao) throws SQLException {
        int updatedRows = dao.updateStudentPhone("98765432101", "Computer Science");
        System.out.println("Updated " + updatedRows + " rows");
    }

    static void batchInsertDemo(StudentDao dao) {
        System.out.println("Demonstrating batch insert (memory efficient for multiple records)...");
        List<String[]> sampleStudents = new ArrayList<>();
        sampleStudents.add(new String[]{"John Doe", "john@email.com", "1234567890", "1995-01-15", "Male", "Computer Science"});
        sampleStudents.add(new String[]{"Jane Smith", "jane@email.com", "0987654321", "1996-05-20", "Female", "Mathematics"});
        sampleStudents.add(new String[]{"Bob Johnson", "bob@email.com", "5555555555", "1997-03-10", "Male", "Physics"});

        try {
            int[] results = dao.insertStudentsBatch(sampleStudents);
            System.out.println("Batch insert completed. Inserted " + results.length + " students.");
        } catch (Exception e) {
            System.out.println("Error in batch insert: " + e.getMessage());
        }
    }

    static void showStudentCount(StudentDao dao) throws SQLException {
        int count = dao.getTotalStudentCount();
        System.out.println("Total students in database: " + count);
    }
}


