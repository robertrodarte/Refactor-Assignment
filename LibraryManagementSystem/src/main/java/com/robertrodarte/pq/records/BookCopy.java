package com.robertrodarte.pq.records;

import java.time.LocalDate;

/**
 * Class for managing book copies
 */
public record BookCopy(
        int id,
        String isbn,
        Status status,
        String holderEmail,
        LocalDate dueDate
) {
    // Enum to keep track of copy status
    public enum Status {AVAILABLE, CHECKED_OUT}
}
