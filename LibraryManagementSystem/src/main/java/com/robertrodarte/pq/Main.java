package com.robertrodarte.pq;

import com.robertrodarte.pq.interfaces.*;
import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.records.BookCopy;
import com.robertrodarte.pq.services.LibraryService;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Period;
import java.util.Scanner;

/**
 * Demonstration of library management system
 */
public class Main {
    private final static String PATH_TO_DATA_DIR = "./src/main/java/com/robertrodarte/pq/data";
    private final static Period LOAN_PERIOD_DAYS = Period.ofDays(14);

    public static void main(String[] args) {
        // Initialize scanner for demo
        Scanner scanner = new Scanner(System.in);

        // Grab path to csv data
        Path dataDir = Paths.get(PATH_TO_DATA_DIR);

        // Create repositories to use to parse csv (can be replaced with DB)
        BookRepository books = new CsvBookRepository(dataDir);
        UserRepository users = new CsvUserRepository(dataDir);

        // Create library service
        LibraryService service = new LibraryService(users, books, LOAN_PERIOD_DAYS);
        System.out.println("Library Service started");

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check all CSVs to see default state... Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        // Register new user
        String name = "Steven Olvera";
        String email = "steven@example.com";
        service.registerUser(name, email);
        System.out.println("New user registered with name " + name + " and email " + email);

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check users.csv... Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        // Register new book
        String isbn = "978-0201633610";
        String title = "Design Patterns: Elements of Reusable Object-Oriented Software";
        String author = "Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides, Grady Booch";
        Book book = service.registerBook(isbn, title, author);
        System.out.println("New book registered with the following information: ");
        System.out.println("ISBN: " + isbn);
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("Book Id: " + book.id());

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check book.csv...Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        // Register a new copy of the book
        String isbnCopy = "978-0201633610";
        BookCopy registeredCopy = service.registerCopy(isbnCopy);
        System.out.println("New copy registered with the following information: ");
        System.out.println("ISBN: " + isbnCopy);
        System.out.println("Copy Id: " + registeredCopy.id());

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check copies.csv...Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        System.out.println("Borrow transaction started...");
        // Create a new transaction to borrow the new copy
        String borrowTitle = "Design Patterns: Elements of Reusable Object-Oriented Software";
        String borrowEmail = "steven@example.com";
        BorrowTransaction borrow = new BorrowTransaction(borrowTitle, borrowEmail);

        // Handle the transaction
        service.process(borrow);
        System.out.println("Borrow transaction complete for the following information: ");
        System.out.println("Title: " + borrowTitle);
        System.out.println("Email: " + borrowEmail);
        System.out.println("Copy Id: " + registeredCopy.id());

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check status in copies.csv...Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        System.out.println("Return transaction started...");
        // Grab the id of copy to return and return the book
        int registeredCopyId = registeredCopy.id();

        // Create a new transaction to return the new book
        ReturnTransaction returnTrans = new ReturnTransaction(registeredCopyId);

        // Handle the transaction
        service.process(returnTrans);
        System.out.println("Return transaction complete for " + registeredCopyId);

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check status in copies.csv....Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        // Unregister the user, copy, and book
        String userEmail = "steven@example.com";
        service.unregisterUser(userEmail);
        service.unregisterCopy(registeredCopyId);
        service.unregisterBook(registeredCopy.isbn());
        System.out.println("Unregistered the following: ");
        System.out.println("User: " + userEmail);
        System.out.println("Copy with Id: " + registeredCopy.id());
        System.out.println("Book with ISBN: " + registeredCopy.isbn());

        // Wait --------------------------------------------------------------------------------------------------------
        System.out.println("Check all csv for removed data...Press ENTER to continue...");
        scanner.nextLine();
        // Wait --------------------------------------------------------------------------------------------------------

        System.out.println("Demo complete!");
        // Close scanner
        scanner.close();
    }
}