package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.records.BookCopy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

/**
 * Class to handle reading and writing to books.csv and copies.csv
 */
public final class CsvBookRepository implements BookRepository {
    // Initialize file paths
    private final Path booksCsv;
    private final Path copiesCsv;

    // Maps
    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<String, List<BookCopy>> copiesByIsbn = new HashMap<>();
    private final Map<Integer, BookCopy> copiesById = new HashMap<>();

    // Stores next id for new books/copies
    int nextBookId = 0;
    int nextCopyId = 0;

    /**
     * Constructor for class
     *
     * @param dataDir Path to directory of csv files
     */
    public CsvBookRepository(Path dataDir) {
        // Create paths to csv files
        this.booksCsv = dataDir.resolve("books.csv");
        this.copiesCsv = dataDir.resolve("copies.csv");
        // Initialize class
        loadAllCsvs();
    }

    public synchronized Book getBookByTitle(String title) {
        // Return the book in the isbn map that matches the title
        for (Book b : booksByIsbn.values()) {
            if (b.title().equalsIgnoreCase(title)) {
                return b;
            }
        }

        // If no book found, print message and return null
        System.out.println("No book found with title: " + title);
        return null;
    }

    @Override
    public synchronized void addBook(Book book) {
        // Grab isbn for validation
        String isbn = book.isbn();
        // Validate book doesn't exists
        if (booksByIsbn.containsKey(isbn)) {
            // Throw error
            throw new RuntimeException("Book with ISBN " + isbn + " already exists");
        }
        // Update map with new book
        booksByIsbn.put(isbn, book);
        // Update the csv with new book
        updateBookCsv();
    }

    @Override
    public synchronized void removeBook(Book book) {
        // Remove book using isbn
        String isbn = book.isbn();
        booksByIsbn.remove(isbn);

        // Remove copies from copiesByIsbn map and store all removed copies
        List<BookCopy> copies = copiesByIsbn.remove(isbn);

        // If there were copies removed, update copiesById map as well
        if (copies != null) {
            for (BookCopy c : copies) {
                copiesById.remove(c.id());
            }
        }

        // Update appropriate csv files
        updateBookCsv();
        updateCopiesCsv();
    }

    @Override
    public synchronized void addCopy(BookCopy copy) {
        // Grab isbn of copy
        String isbn = copy.isbn();

        // Update id map
        copiesById.put(copy.id(), copy);

        // Update isbn map
        // 1. Get the list of copies for isbn, create if no list exists
        List<BookCopy> copies = copiesByIsbn.computeIfAbsent(isbn, k -> new ArrayList<>());
        // 2. Add new copy to existing list or the new list
        copies.add(copy);

        // Update appropriate csv files
        updateCopiesCsv();
    }

    @Override
    public synchronized void removeCopy(BookCopy copy) {
        // Grab isbn of copy
        String isbn = copy.isbn();

        // Remove copy from id map
        copiesById.remove(copy.id());

        // Get all copies from isbn  map
        List<BookCopy> copies = copiesByIsbn.get(isbn);
        if (copies != null) {
            // Remove the copy in isbn map that has same id as copy to remove
            copies.removeIf(c -> Objects.equals(c.id(), copy.id()));
            // If no more copies exists for that isbn, remove the isbn key
            if (copies.isEmpty()) {
                copiesByIsbn.remove(isbn);
            }
        }

        // Update appropriate csv file
        updateCopiesCsv();
    }

    @Override
    public synchronized BookCopy getCopyByTitle(String title) {
        // Get the book by the title
        Book book = getBookByTitle(title);
        // If no book exists, return nothing and print message
        if (book == null) {
            System.out.println("Book with title " + title + " does not exist");
            return null;
        }

        // Get the book isbn
        String isbn = book.isbn();

        // Find all copies with the book isbn
        List<BookCopy> copies = copiesByIsbn.get(isbn);
        // If no copies exist, return and print message
        if (copies == null) {
            System.out.println("There are no copies with title " + title);
            return null;
        }

        // Return first copy that is available
        for (BookCopy c : copies) {
            if (c.status() == BookCopy.Status.AVAILABLE) {
                return c;
            }
        }

        // If we reach here, there are no copies available
        System.out.println("There are no copies available with title " + title);
        return null;
    }

    @Override
    public synchronized BookCopy getCopyById(int copyId) {
        return copiesById.get(copyId);
    }

    @Override
    public synchronized void updateBookCopy(BookCopy updatedCopy) {
        // Replace in the id map
        copiesById.put(updatedCopy.id(), updatedCopy);

        // Get all copies with same isbn
        List<BookCopy> copies = copiesByIsbn.get(updatedCopy.isbn());
        if (copies != null) {
            // Find the index where copy id matches new copy
            for (int i = 0; i < copies.size(); i++) {
                if (copies.get(i).id() == updatedCopy.id()) {
                    // Replace it in the isbn map
                    copies.set(i, updatedCopy);
                    break;
                }
            }
        }

        // Update appropriate csv file
        updateCopiesCsv();
    }

    @Override
    public int allocateBookId() {
        return nextBookId++;
    }

    @Override
    public int allocateCopyId() {
        return nextCopyId++;
    }

    @Override
    public synchronized Book getBookByIsbn(String isbn) {
        return booksByIsbn.get(isbn);
    }

    @Override
    public synchronized List<BookCopy> getCopiesByIsbn(String isbn) {
        // Get copies
        List<BookCopy> copies = copiesByIsbn.get(isbn);

        // If null, return an empty list
        if (copies == null) {
            return Collections.emptyList();
        }

        // Otherwise, return a copy for safety
        return List.copyOf(copies);
    }

    /**
     * Initializes booksByIsbn, copiesById, and copiesByIsbn from books.csv and copies.csv
     * Uses Apache Commons CSV to easily parse CSV files
     */
    private synchronized void loadAllCsvs() {
        try {
            // If books.csv file exists
            if (Files.exists(booksCsv)) {
                // Open a reader
                try (var in = Files.newBufferedReader(booksCsv, StandardCharsets.UTF_8);
                     // Description of how to parse
                     var parser = CSVFormat.DEFAULT.builder()
                             // Name columns
                             .setHeader()
                             // Don't return header as data row
                             .setSkipHeaderRecord(true)
                             // Skip blank lines
                             .setIgnoreEmptyLines(true)
                             // Trim trailing or leading spaces
                             .setTrim(true)
                             // Skip lines with #, these are comments
                             .setCommentMarker('#')
                             // Build the CSV format
                             .build()
                             // Creates parser
                             .parse(in)) {

                    // Initialize
                    booksByIsbn.clear();

                    // For each line in csv file
                    for (CSVRecord r : parser) {
                        // Grab data from csv file
                        int id = Integer.parseInt(r.get("id"));
                        String isbn = r.get("isbn");
                        String title = r.get("title");
                        String author = r.get("author");
                        // Create new Book
                        Book book = new Book(id, isbn, title, author);
                        // Store book in isbn map
                        booksByIsbn.put(isbn, book);
                    }
                }
            }

            // Set book id to last id referenced in file
            int maxBookId = 0;
            for (Book b : booksByIsbn.values()) {
                if (b.id() > maxBookId) maxBookId = b.id();
            }
            this.nextBookId = maxBookId + 1;

            // If copies.csv exists
            if (Files.exists(copiesCsv)) {
                // Open a reader
                try (var in = Files.newBufferedReader(copiesCsv, StandardCharsets.UTF_8);
                     // Description of how to parse
                     var parser = CSVFormat.DEFAULT.builder()
                             // Name columns
                             .setHeader()
                             // Don't return header as data row
                             .setSkipHeaderRecord(true)
                             // Skip blank lines
                             .setIgnoreEmptyLines(true)
                             // Trim trailing or leading spaces
                             .setTrim(true)
                             // Skip lines with #, these are comments
                             .setCommentMarker('#')
                             // Build the CSV format
                             .build()
                             // Creates parser
                             .parse(in)) {

                    // Initialize
                    copiesById.clear();
                    copiesByIsbn.clear();

                    // For each line in csv file
                    for (CSVRecord r : parser) {
                        // Grab data from csv file
                        int id = Integer.parseInt(r.get("id"));
                        String isbn = r.get("isbn");
                        BookCopy.Status status = BookCopy.Status.valueOf(r.get("status").toUpperCase());
                        String holder = r.get("holders_email");
                        // Convert to null for consistency if needed
                        if (holder == null || holder.isBlank()) {
                            holder = null;
                        }
                        String dueStr = r.get("due_date");
                        // // Convert to null for consistency, otherwise convert str to time
                        LocalDate due = (dueStr == null || dueStr.isBlank()) ? null : LocalDate.parse(dueStr);

                        // Create new copy
                        BookCopy c = new BookCopy(id, isbn, status, holder, due);
                        // Store copy in id and isbn maps
                        copiesById.put(id, c);
                        List<BookCopy> copies = copiesByIsbn.computeIfAbsent(isbn, k -> new ArrayList<>());
                        copies.add(c);
                    }
                }
            }

            // Set copy id to last id referenced in file
            int maxCopyId = 0;
            for (BookCopy c : copiesById.values()) {
                if (c.id() > maxCopyId) maxCopyId = c.id();
            }
            this.nextCopyId = maxCopyId + 1;

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load CSV files: ", e);
        }
    }

    /**
     * Update the books.csv file using Apache Commons CSV.
     */
    private void updateBookCsv() {
        try {
            // Ensure folder exists and create if missing
            Files.createDirectories(booksCsv.getParent());
            // Write a tmp file for safety
            Path tmp = booksCsv.resolveSibling(booksCsv.getFileName() + ".tmp");

            // Open a writer + CSV printer
            try (var w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8);
                 var csv = new CSVPrinter(
                         w,
                         // Set printer headers to be written
                         CSVFormat.DEFAULT.builder()
                                 .setHeader("id", "isbn", "title", "author")
                                 .build())) {

                // Create a list of books using the isbn map
                var books = new ArrayList<>(booksByIsbn.values());
                // Sort the list so always the same in csv
                books.sort(Comparator.comparing(Book::isbn));

                // For each book, write a line in the csv file
                for (Book b : books) {
                    csv.printRecord(b.id(), b.isbn(), b.title(), b.author());
                }
            }

            // Replace the actual file with the tmp file
            Files.move(tmp, booksCsv, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to update book.csv files: ", e);
        }
    }

    /**
     * Update the copies.csv file using Apache Commons CSV.
     */
    private void updateCopiesCsv() {
        try {
            // Ensure folder exists and create if missing
            Files.createDirectories(copiesCsv.getParent());
            // Write a tmp file for safety
            Path tmp = copiesCsv.resolveSibling(copiesCsv.getFileName() + ".tmp");

            // Open a writer + CSV printer
            try (var w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8);
                 var csv = new CSVPrinter(
                         w,
                         // Set printer headers to be written
                         CSVFormat.DEFAULT.builder()
                                 .setHeader("id", "isbn", "status", "holders_email", "due_date")
                                 .build())) {

                // Create a list of copies using the id's
                var copies = new ArrayList<>(copiesById.values());
                // Sort the list so always the same in csv
                copies.sort(Comparator.comparingInt(BookCopy::id));

                // For each book, write a line in the csv file
                for (BookCopy c : copies) {
                    csv.printRecord(
                            c.id(),
                            c.isbn(),
                            c.status().name(),
                            // If email or due date is null, replace with empty string
                            // Otherwise, write the data
                            c.holderEmail() == null ? "" : c.holderEmail(),
                            c.dueDate() == null ? "" : c.dueDate()
                    );
                }
            }

            // Replace the actual file with the tmp file
            Files.move(tmp, copiesCsv, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to update copies.csv files: ", e);
        }
    }
}
