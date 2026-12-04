import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

class Book {
    private int id;
    private String title;
    private String author;
    private boolean issued;

    Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.issued = false;
    }

    int getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getAuthor() {
        return author;
    }

    boolean isIssued() {
        return issued;
    }

    void issue() {
        issued = true;
    }

    void returnBook() {
        issued = false;
    }

    void displayBook() {
        String status = issued ? "Issued" : "Available";
        System.out.printf("%-6d %-30s %-25s %-12s%n", id, title, author, status);
    }
}

class Library {
    private ArrayList<Book> books;
    private ArrayList<String> history;
    private int nextBookId;
    private DateTimeFormatter dateFormat;

    Library() {
        books = new ArrayList<>();
        history = new ArrayList<>();
        nextBookId = 1;
        dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    }

    void addBook(String title, String author) {
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)
                    && book.getAuthor().equalsIgnoreCase(author)) {
                System.out.println("This book is already present in the library.");
                return;
            }
        }

        Book newBook = new Book(nextBookId, title, author);
        books.add(newBook);
        nextBookId++;
        addHistory("Added book: " + title + " (ID: " + newBook.getId() + ")");
        System.out.println("Book added successfully. Book ID: " + newBook.getId());
    }

    void showAvailableBooks() {
        System.out.println("\nAVAILABLE BOOKS");
        printTableHeading();
        boolean found = false;

        for (Book book : books) {
            if (!book.isIssued()) {
                book.displayBook();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No books are currently available.");
        }
    }

    void showIssuedBooks() {
        System.out.println("\nISSUED BOOKS");
        printTableHeading();
        boolean found = false;

        for (Book book : books) {
            if (book.isIssued()) {
                book.displayBook();
                found = true;
            }
        }

        if (!found) {
            System.out.println("There are no issued books.");
        }
    }

    void searchBook(String searchText) {
        boolean found = false;
        System.out.println("\nSEARCH RESULTS");
        printTableHeading();

        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(searchText.toLowerCase())
                    || book.getAuthor().toLowerCase().contains(searchText.toLowerCase())) {
                book.displayBook();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No book found with that title or author.");
        }
    }

    void issueBook(int bookId) {
        Book book = findBookById(bookId);

        if (book == null) {
            System.out.println("Book ID not found.");
            return;
        }

        if (book.isIssued()) {
            System.out.println("This book is already issued.");
            return;
        }

        book.issue();
        addHistory("Issued book: " + book.getTitle() + " (ID: " + book.getId() + ")");
        System.out.println("Book issued successfully.");
    }

    void returnBook(int bookId) {
        Book book = findBookById(bookId);

        if (book == null) {
            System.out.println("Book ID not found.");
            return;
        }

        if (!book.isIssued()) {
            System.out.println("This book was not issued, so it cannot be returned.");
            return;
        }

        book.returnBook();
        addHistory("Returned book: " + book.getTitle() + " (ID: " + book.getId() + ")");
        System.out.println("Book returned successfully.");
    }

    void removeBook(int bookId) {
        Book book = findBookById(bookId);

        if (book == null) {
            System.out.println("Book ID not found.");
            return;
        }

        if (book.isIssued()) {
            System.out.println("This book is currently issued. Return it before removing it.");
            return;
        }

        books.remove(book);
        addHistory("Removed book: " + book.getTitle() + " (ID: " + book.getId() + ")");
        System.out.println("Book removed successfully.");
    }

    void showStatistics() {
        int availableCount = 0;
        int issuedCount = 0;

        for (Book book : books) {
            if (book.isIssued()) {
                issuedCount++;
            } else {
                availableCount++;
            }
        }

        System.out.println("\nLIBRARY STATISTICS");
        System.out.println("Total books     : " + books.size());
        System.out.println("Available books : " + availableCount);
        System.out.println("Issued books    : " + issuedCount);
    }

    void showHistory() {
        System.out.println("\nLIBRARY ACTIVITY HISTORY");

        if (history.isEmpty()) {
            System.out.println("No activity has been recorded yet.");
            return;
        }

        for (int i = 0; i < history.size(); i++) {
            System.out.println((i + 1) + ". " + history.get(i));
        }
    }

    private Book findBookById(int bookId) {
        for (Book book : books) {
            if (book.getId() == bookId) {
                return book;
            }
        }
        return null;
    }

    private void addHistory(String activity) {
        String time = LocalDateTime.now().format(dateFormat);
        history.add(time + " - " + activity);
    }

    private void printTableHeading() {
        System.out.printf("%-6s %-30s %-25s %-12s%n", "ID", "TITLE", "AUTHOR", "STATUS");
        System.out.println("--------------------------------------------------------------------------");
    }
}

public class Project_3 {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Library library = new Library();
        boolean running = true;

        System.out.println("========================================");
        System.out.println("          LIBRARY MANAGEMENT SYSTEM");
        System.out.println("========================================");

        while (running) {
            showMenu();
            int choice = readInteger("Enter your choice: ");

            switch (choice) {
                case 1:
                    addBook(library);
                    break;
                case 2:
                    library.showAvailableBooks();
                    break;
                case 3:
                    library.showIssuedBooks();
                    break;
                case 4:
                    searchBook(library);
                    break;
                case 5:
                    library.issueBook(readInteger("Enter book ID to issue: "));
                    break;
                case 6:
                    library.returnBook(readInteger("Enter book ID to return: "));
                    break;
                case 7:
                    library.removeBook(readInteger("Enter book ID to remove: "));
                    break;
                case 8:
                    library.showStatistics();
                    break;
                case 9:
                    library.showHistory();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using the Library Management System.");
                    break;
                default:
                    System.out.println("Invalid choice. Please select a number from the menu.");
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void showMenu() {
        System.out.println("------------- MAIN MENU -------------");
        System.out.println("1. Add a book");
        System.out.println("2. Show available books");
        System.out.println("3. Show issued books");
        System.out.println("4. Search books by title or author");
        System.out.println("5. Issue a book");
        System.out.println("6. Return a book");
        System.out.println("7. Remove a book");
        System.out.println("8. Show library statistics");
        System.out.println("9. Show activity history");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------");
    }

    private static void addBook(Library library) {
        String title = readText("Enter book title: ");
        String author = readText("Enter author name: ");
        library.addBook(title, author);
    }

    private static void searchBook(Library library) {
        String searchText = readText("Enter book title or author to search: ");
        library.searchBook(searchText);
    }

    private static String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int readInteger(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
