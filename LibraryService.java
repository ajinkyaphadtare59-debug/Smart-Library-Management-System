import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CRUD operations, search, issue/return tracking, and fine calculation
 * using JDBC PreparedStatement and MySQL.
 */
public class LibraryService {

    private static final double FINE_PER_DAY = 5.0;
    private static final int LOAN_DAYS = 14;

    public void addBook(String title, String author, String isbn, int copies) {
        String sql = "INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setInt(4, copies);
            ps.setInt(5, copies);
            ps.executeUpdate();
            System.out.println("Book added successfully.");
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
        }
    }

    public List<String> searchBooks(String keyword) {
        List<String> results = new ArrayList<>();
        String sql = "SELECT book_id, title, author, isbn, available_copies FROM books "
                   + "WHERE title LIKE ? OR author LIKE ? ORDER BY title ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(String.format(
                        "[ID: %d] %s by %s (ISBN: %s) - Available: %d",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("isbn"),
                        rs.getInt("available_copies")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
        }
        return results;
    }

    public void deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Book deleted successfully.");
            } else {
                System.out.println("No book found with ID: " + bookId);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
        }
    }

    public void registerStudent(String name, String email, String department, String phone) {
        String sql = "INSERT INTO students (name, email, department, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, department);
            ps.setString(4, phone);
            ps.executeUpdate();
            System.out.println("Student registered successfully.");
        } catch (SQLException e) {
            System.err.println("Error registering student: " + e.getMessage());
        }
    }

    public void issueBook(int bookId, int studentId) {
        String checkSql = "SELECT available_copies FROM books WHERE book_id = ?";
        String insertSql = "INSERT INTO issued_books (book_id, student_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'ISSUED')";
        String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, bookId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next() || rs.getInt("available_copies") <= 0) {
                        System.out.println("Book is unavailable or does not exist.");
                        conn.rollback();
                        return;
                    }
                }
            }

            LocalDate today = LocalDate.now();
            LocalDate dueDate = today.plusDays(LOAN_DAYS);

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                insertPs.setInt(1, bookId);
                insertPs.setInt(2, studentId);
                insertPs.setDate(3, Date.valueOf(today));
                insertPs.setDate(4, Date.valueOf(dueDate));
                insertPs.executeUpdate();

                updatePs.setInt(1, bookId);
                updatePs.executeUpdate();
                conn.commit();
                System.out.println("Book issued! Due date: " + dueDate);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
        }
    }

    public void returnBook(int issueId) {
        String fetchSql = "SELECT book_id, due_date, status FROM issued_books WHERE issue_id = ?";
        String updateIssueSql = "UPDATE issued_books SET return_date = ?, fine_amount = ?, status = 'RETURNED' WHERE issue_id = ?";
        String updateBookSql = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int bookId;
            LocalDate dueDate;

            try (PreparedStatement fetchPs = conn.prepareStatement(fetchSql)) {
                fetchPs.setInt(1, issueId);
                try (ResultSet rs = fetchPs.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Issue record not found.");
                        conn.rollback();
                        return;
                    }
                    if ("RETURNED".equals(rs.getString("status"))) {
                        System.out.println("Book already returned.");
                        conn.rollback();
                        return;
                    }
                    bookId = rs.getInt("book_id");
                    dueDate = rs.getDate("due_date").toLocalDate();
                }
            }

            LocalDate returnDate = LocalDate.now();
            long overdueDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
            double fine = overdueDays * FINE_PER_DAY;

            try (PreparedStatement issuePs = conn.prepareStatement(updateIssueSql);
                 PreparedStatement bookPs = conn.prepareStatement(updateBookSql)) {
                issuePs.setDate(1, Date.valueOf(returnDate));
                issuePs.setDouble(2, fine);
                issuePs.setInt(3, issueId);
                issuePs.executeUpdate();

                bookPs.setInt(1, bookId);
                bookPs.executeUpdate();
                conn.commit();
                System.out.printf("Book returned! Overdue days: %d | Fine: Rs. %.2f%n", overdueDays, fine);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
    }

    public void viewIssuedBooks() {
        String sql = "SELECT ib.issue_id, b.title, s.name, ib.issue_date, ib.due_date, ib.status, ib.fine_amount "
                   + "FROM issued_books ib "
                   + "INNER JOIN books b ON ib.book_id = b.book_id "
                   + "INNER JOIN students s ON ib.student_id = s.student_id "
                   + "ORDER BY ib.issue_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- Issued Books Report ---");
            while (rs.next()) {
                System.out.printf(
                    "Issue #%d | Book: %s | Student: %s | Issued: %s | Due: %s | Status: %s | Fine: Rs. %.2f%n",
                    rs.getInt("issue_id"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getString("status"),
                    rs.getDouble("fine_amount")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issued books: " + e.getMessage());
        }
    }
}
