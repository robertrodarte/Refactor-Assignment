package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.records.User;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

/**
 * Class to handle reading and writing to users.csv
 */
public final class CsvUserRepository implements UserRepository {
    // Initialize file paths
    private final Path usersCsv;

    // Maps
    private final Map<String, User> usersByEmail = new HashMap<>();

    /**
     * Constructor for class
     *
     * @param dataDir Path to directory of csv files
     */
    public CsvUserRepository(Path dataDir) {
        this.usersCsv = dataDir.resolve("users.csv");
        loadUsersCsv();
    }

    @Override
    public synchronized void addUser(User user) {
        // Catch null users
        Objects.requireNonNull(user, "User cannot be null");
        // Grab users email for map
        String email = norm(user.email());
        // Validate user doesn't exists yet
        if (usersByEmail.containsKey(email)) {
            throw new IllegalStateException("Email already exists: " + email);
        }
        // Store user in map
        usersByEmail.put(email, user);
        // Update file
        updateUsersCsv();
    }

    @Override
    public synchronized void removeByEmail(String email) {
        // Try to remove user and if user was removed, update csv
        if (usersByEmail.remove(norm(email)) != null) {
            // Update file
            updateUsersCsv();
        }
    }


    @Override
    public synchronized User findByEmail(String email) {
        // Search map for email and return the user
        return usersByEmail.get(norm(email));
    }

    /**
     * Used to ensure normalization of strings for maps
     *
     * @param s String to normalize
     * @return Normalized string
     */
    private static String norm(String s) {
        // Validation
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException("String cannot be null or blank");
        }

        // Make all lower case and remove white space.
        return s.trim().toLowerCase();
    }

    /**
     * Initializes usersByEmail from users.csv
     * Uses Apache Commons CSV to easily parse CSV file
     */
    private synchronized void loadUsersCsv() {
        try {
            // Check if users.csv file exists
            if (!Files.exists(usersCsv)) {
                return;
            }
            // Open a reader
            try (var in = Files.newBufferedReader(usersCsv, StandardCharsets.UTF_8);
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
                usersByEmail.clear();

                // For each line in csv file
                for (CSVRecord r : parser) {
                    // Grab data from csv file
                    String name = r.get("name");
                    String email = r.get("email");
                    // Create new User
                    User user = new User(name, email);
                    // Store user in map
                    usersByEmail.put(norm(email), user);
                }
            }

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load CSV file: ", e);
        }
    }

    /**
     * Update the users.csv file using Apache Commons CSV.
     */
    private void updateUsersCsv() {
        try {
            // Ensure folder exists and create if missing
            Files.createDirectories(usersCsv.getParent());
            // Write a tmp file for safety
            Path tmp = usersCsv.resolveSibling(usersCsv.getFileName() + ".tmp");

            // Open a writer + CSV printer
            try (var w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8);
                 var csv = new CSVPrinter(
                         w,
                         // Set printer headers to be written
                         CSVFormat.DEFAULT.builder()
                                 .setHeader("name", "email")
                                 .build())) {

                // Create a list of users using emails
                var users = new ArrayList<>(usersByEmail.values());
                // Sort the list so always the same in csv
                users.sort(Comparator.comparing(u -> u.email().toLowerCase()));

                // For each user, write a line in the csv file
                for (User u : users) {
                    csv.printRecord(u.name(), u.email());
                }
            }

            // Replace the actual file with the tmp file
            Files.move(tmp, usersCsv, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to update copies.csv files: ", e);
        }
    }

}
