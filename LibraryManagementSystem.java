package library;
import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {

    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root";
    static final String PASS = "root"; // change

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(URL, USER, PASS);

            while (true) {
                System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
                System.out.println("1. Add Book");
                System.out.println("2. View Books");
                System.out.println("3. Add Member");
                System.out.println("4. Issue Book");
                System.out.println("5. Return Book");
                System.out.println("6. Exit");
                System.out.println(" Enter your choice");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> addBook(con);
                    case 2 -> viewBooks(con);
                    case 3 -> addMember(con);
                    case 4 -> issueBook(con);
                    case 5 -> returnBook(con);
                    case 6 -> System.exit(0);
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // ---------------- ADD BOOK ----------------
    static void addBook(Connection con) throws Exception {
        System.out.print("Enter Book ID: ");
        String id = sc.next();

        sc.nextLine();
        System.out.print("Enter Title: ");
        String title = sc.nextLine();

        System.out.print("Enter Author: ");
        String author = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Copies: ");
        int copies = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO books VALUES (?, ?, ?, ?, ?)");

        ps.setString(1, id);
        ps.setString(2, title);
        ps.setString(3, author);
        ps.setString(4, category);
        ps.setInt(5, copies);

        ps.executeUpdate();
        System.out.println("✅ Book Added");
    }

    // ---------------- VIEW BOOKS ----------------
    static void viewBooks(Connection con) throws Exception {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM books");

        while (rs.next()) {
            System.out.println(
                rs.getString("book_id") + " | " +
                rs.getString("title") + " | " +
                rs.getString("author") + " | " +
                rs.getInt("copies"));
        }
    }

    // ---------------- ADD MEMBER ----------------
    static void addMember(Connection con) throws Exception {
        System.out.print("Enter Member ID: ");
        String id = sc.next();

        sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO members VALUES (?, ?)");

        ps.setString(1, id);
        ps.setString(2, name);

        ps.executeUpdate();
        System.out.println("✅ Member Added");
    }

    // ---------------- ISSUE BOOK ----------------
    static void issueBook(Connection con) throws Exception {
        System.out.print("Enter Member ID: ");
        String mid = sc.next();

        System.out.print("Enter Book ID: ");
        String bid = sc.next();

        // check copies
        PreparedStatement check = con.prepareStatement(
            "SELECT copies FROM books WHERE book_id=?");
        check.setString(1, bid);

        ResultSet rs = check.executeQuery();

        if (rs.next() && rs.getInt("copies") > 0) {

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO issued_books VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY))");

            ps.setString(1, bid);
            ps.setString(2, mid);
            ps.executeUpdate();

            PreparedStatement update = con.prepareStatement(
                "UPDATE books SET copies=copies-1 WHERE book_id=?");
            update.setString(1, bid);
            update.executeUpdate();

            System.out.println("✅ Book Issued");
        } else {
            System.out.println("❌ Book not available");
        }
    }

    // ---------------- RETURN BOOK ----------------
    static void returnBook(Connection con) throws Exception {
        System.out.print("Enter Book ID: ");
        String bid = sc.next();

        PreparedStatement ps = con.prepareStatement(
            "SELECT due_date FROM issued_books WHERE book_id=?");
        ps.setString(1, bid);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Timestamp due = rs.getTimestamp("due_date");
            Timestamp now = new Timestamp(System.currentTimeMillis());

            long diff = now.getTime() - due.getTime();
            long days = diff / (1000 * 60 * 60 * 24);

            int fine = 0;
            if (days > 0) fine = (int) days * 5;

            System.out.println("Late Days: " + Math.max(days, 0));
            System.out.println("Fine: Rs " + fine);

            PreparedStatement del = con.prepareStatement(
                "DELETE FROM issued_books WHERE book_id=?");
            del.setString(1, bid);
            del.executeUpdate();

            PreparedStatement upd = con.prepareStatement(
                "UPDATE books SET copies=copies+1 WHERE book_id=?");
            upd.setString(1, bid);
            upd.executeUpdate();

        } else {
            System.out.println("❌ Book not issued");
        }
    }
}