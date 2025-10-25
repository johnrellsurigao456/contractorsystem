package main;

import java.sql.*;
import java.util.Scanner;

public class Main {

    private static final String DB_URL = "jdbc:sqlite:contractors.db";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        createTables(); // auto-create tables if not exist

        if (!login(scanner)) {
            System.out.println("❌ Invalid login. Exiting...");
            return;
        }

        System.out.println("✅ Login successful! Welcome, Admin.");

        while (true) {
            System.out.println("\n===== Contractor Tracking System =====");
            System.out.println("1. Add Contractor");
            System.out.println("2. View Contractors");
            System.out.println("3. Update Contractor");
            System.out.println("4. Delete Contractor");
            System.out.println("5. Add Project");
            System.out.println("6. View Projects");
            System.out.println("7. Add Expense");
            System.out.println("8. View Expenses");
            System.out.println("9. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: addContractor(scanner); break;
                case 2: viewContractors(); break;
                case 3: updateContractor(scanner); break;
                case 4: deleteContractor(scanner); break;
                case 5: addProject(scanner); break;
                case 6: viewProjects(); break;
                case 7: addExpense(scanner); break;
                case 8: viewExpenses(); break;
                case 9:
                    System.out.println("🔁 Returning to Contractor Tracking System...");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ---------------- LOGIN ----------------
    private static boolean login(Scanner scanner) {
        String adminUser = "admin";
        String adminPass = "12345";

        System.out.print("Enter username: ");
        String user = scanner.nextLine();
        System.out.print("Enter password: ");
        String pass = scanner.nextLine();

        return user.equals(adminUser) && pass.equals(adminPass);
    }

    // ---------------- TABLE CREATION ----------------
    private static void createTables() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String contractors = "CREATE TABLE IF NOT EXISTS contractors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "project TEXT, " +
                    "contact TEXT, " +
                    "location TEXT, " +
                    "budget REAL)";

            String projects = "CREATE TABLE IF NOT EXISTS tbl_projects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "project_name TEXT NOT NULL, " +
                    "start_date TEXT, " +
                    "end_date TEXT, " +
                    "contractor_id INTEGER, " +
                    "FOREIGN KEY (contractor_id) REFERENCES contractors(id))";

            String expenses = "CREATE TABLE IF NOT EXISTS tbl_expenses (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "project_id INTEGER, " +
                    "description TEXT, " +
                    "amount REAL, " +
                    "FOREIGN KEY (project_id) REFERENCES tbl_projects(id))";

            stmt.execute(contractors);
            stmt.execute(projects);
            stmt.execute(expenses); 

            System.out.println("✅ Tables created successfully.");

        } catch (SQLException e) {
            System.out.println("❌ Error creating tables: " + e.getMessage());
        }
    }

    // ---------------- CONTRACTOR METHODS ----------------
    private static void addContractor(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO contractors (name, project, contact, location, budget) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.print("Enter contractor name: ");
            String name = scanner.nextLine();
            System.out.print("Enter project: ");
            String project = scanner.nextLine();
            System.out.print("Enter contact: ");
            String contact = scanner.nextLine();
            System.out.print("Enter location: ");
            String location = scanner.nextLine();
            System.out.print("Enter budget: ");
            double budget = scanner.nextDouble();
            scanner.nextLine();

            pstmt.setString(1, name);
            pstmt.setString(2, project);
            pstmt.setString(3, contact);
            pstmt.setString(4, location);
            pstmt.setDouble(5, budget);
            pstmt.executeUpdate();

            System.out.println("✅ Contractor added successfully.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void viewContractors() {
        Main mainObj = new Main();
        String sql = "SELECT * FROM contractors";
        String[] headers = {"ID", "Name", "Project", "Contact", "Location", "Budget"};
        String[] columns = {"id", "name", "project", "contact", "location", "budget"};
        mainObj.viewRecords(sql, headers, columns);
    }

    private static void updateContractor(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "UPDATE contractors SET name=?, project=?, contact=?, location=?, budget=? WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.print("Enter contractor ID to update: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Enter new name: ");
            String name = scanner.nextLine();
            System.out.print("Enter new project: ");
            String project = scanner.nextLine();
            System.out.print("Enter new contact: ");
            String contact = scanner.nextLine();
            System.out.print("Enter new location: ");
            String location = scanner.nextLine();
            System.out.print("Enter new budget: ");
            double budget = scanner.nextDouble();
            scanner.nextLine();

            pstmt.setString(1, name);
            pstmt.setString(2, project);
            pstmt.setString(3, contact);
            pstmt.setString(4, location);
            pstmt.setDouble(5, budget);
            pstmt.setInt(6, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Contractor updated successfully.");
            else
                System.out.println("⚠️ Contractor ID not found.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void deleteContractor(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "DELETE FROM contractors WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.print("Enter contractor ID to delete: ");
            int id = scanner.nextInt();

            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Contractor deleted successfully.");
            else
                System.out.println("⚠️ Contractor ID not found.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // ---------------- PROJECT METHODS ----------------
    private static void addProject(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO tbl_projects (project_name, start_date, end_date, contractor_id) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.print("Enter project name: ");
            String name = scanner.nextLine();
            System.out.print("Enter start date (YYYY-MM-DD): ");
            String start = scanner.nextLine();
            System.out.print("Enter end date (YYYY-MM-DD): ");
            String end = scanner.nextLine();
            System.out.print("Enter contractor ID: ");
            int cid = scanner.nextInt();
            scanner.nextLine();

            pstmt.setString(1, name);
            pstmt.setString(2, start);
            pstmt.setString(3, end);
            pstmt.setInt(4, cid);
            pstmt.executeUpdate();

            System.out.println("✅ Project added successfully.");
        } catch (Exception e) {
            System.out.println("❌ Error adding project: " + e.getMessage());
        }
    }

    private static void viewProjects() {
        Main mainObj = new Main();
        String sql = "SELECT * FROM tbl_projects";
        String[] headers = {"ID", "Project Name", "Start Date", "End Date", "Contractor ID"};
        String[] columns = {"id", "project_name", "start_date", "end_date", "contractor_id"};
        mainObj.viewRecords(sql, headers, columns);
    }

    // ---------------- EXPENSE METHODS ----------------
    private static void addExpense(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO tbl_expenses (project_id, description, amount) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.print("Enter project ID: ");
            int pid = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter expense description: ");
            String desc = scanner.nextLine();
            System.out.print("Enter amount: ");
            double amt = scanner.nextDouble();
            scanner.nextLine();

            pstmt.setInt(1, pid);
            pstmt.setString(2, desc);
            pstmt.setDouble(3, amt);
            pstmt.executeUpdate();

            System.out.println("✅ Expense added successfully.");
        } catch (Exception e) {
            System.out.println("❌ Error adding expense: " + e.getMessage());
        }
    }

    private static void viewExpenses() {
        Main mainObj = new Main();
        String sql = "SELECT * FROM tbl_expenses";
        String[] headers = {"ID", "Project ID", "Description", "Amount"};
        String[] columns = {"id", "project_id", "description", "amount"};
        mainObj.viewRecords(sql, headers, columns);
    }

    // ---------------- GENERIC VIEW METHOD ----------------
    public void viewRecords(String sqlQuery, String[] columnHeaders, String[] columnNames) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
             ResultSet rs = pstmt.executeQuery()) {

            // Print header
            System.out.println("------------------------------------------------------------");
            for (String header : columnHeaders) {
                System.out.printf("%-20s", header);
            }
            System.out.println();
            System.out.println("------------------------------------------------------------");

            // Print data
            while (rs.next()) {
                for (String col : columnNames) {
                    System.out.printf("%-20s", rs.getString(col));
                }
                System.out.println();
            }
            System.out.println("------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("❌ Error retrieving data: " + e.getMessage());
        }
    }

    private Connection connectDB() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("❌ Connection error: " + e.getMessage());
            return null;
        }
    }
}

