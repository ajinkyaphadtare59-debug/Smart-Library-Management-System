import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Smart Library Management System.
 */
public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Smart Library Management System ===");
                System.out.println("1. Add Book");
                System.out.println("2. Search Books");
                System.out.println("3. Delete Book");
                System.out.println("4. Register Student");
                System.out.println("5. Issue Book");
                System.out.println("6. Return Book");
                System.out.println("7. View Issued Books");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        System.out.print("Title: ");
                        String title = scanner.nextLine();
                        System.out.print("Author: ");
                        String author = scanner.nextLine();
                        System.out.print("ISBN: ");
                        String isbn = scanner.nextLine();
                        System.out.print("Copies: ");
                        int copies = Integer.parseInt(scanner.nextLine().trim());
                        service.addBook(title, author, isbn, copies);
                        break;
                    case 2:
                        System.out.print("Enter title or author keyword: ");
                        List<String> books = service.searchBooks(scanner.nextLine());
                        if (books.isEmpty()) {
                            System.out.println("No matching books found.");
                        } else {
                            books.forEach(System.out::println);
                        }
                        break;
                    case 3:
                        System.out.print("Enter Book ID to delete: ");
                        service.deleteBook(Integer.parseInt(scanner.nextLine().trim()));
                        break;
                    case 4:
                        System.out.print("Student Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Department: ");
                        String dept = scanner.nextLine();
                        System.out.print("Phone: ");
                        String phone = scanner.nextLine();
                        service.registerStudent(name, email, dept, phone);
                        break;
                    case 5:
                        System.out.print("Book ID: ");
                        int bookId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Student ID: ");
                        int studentId = Integer.parseInt(scanner.nextLine().trim());
                        service.issueBook(bookId, studentId);
                        break;
                    case 6:
                        System.out.print("Issue ID: ");
                        int issueId = Integer.parseInt(scanner.nextLine().trim());
                        service.returnBook(issueId);
                        break;
                    case 7:
                        service.viewIssuedBooks();
                        break;
                    case 0:
                        System.out.println("Exiting Smart Library Management System.");
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }
        }
    }
}
