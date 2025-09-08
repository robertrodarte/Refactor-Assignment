package com.robertrodarte.pq;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentTest {
    @Test
    void constructorValidateRequired() {
        // Null redId
        assertThrows(IllegalArgumentException.class, () -> new Student(null, "Test", "test@test", 3.5, 15));
        // Empty redId
        assertThrows(IllegalArgumentException.class, () -> new Student("", "Test", "test@test", 3.5, 15));
        // Null name
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", null, "test@test", 3.5, 15));
        // Empty name
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "", "test@test", 3.5, 15));
        // Null email
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", null, 3.5, 15));
        // Empty name
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", "", 3.5, 15));
    }

    @Test
    void constructorValidateGpaAndUnits() {
        // GPA less than 0
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", "test@test", -3.5, 15));
        // GPA over 4.0
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", "test@test", 4.5, 15));
        // Units less than 0
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", "test@test", 3.5, -15));
        // Units over than 150
        assertThrows(IllegalArgumentException.class, () -> new Student("12345", "Test", "test@test", 3.5, 200));
    }

    @Test
    void ValidatePriorityFormula() {
        // Create student
        Student s1 = new Student("12345", "s1", "s1@test", 3.0, 10);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("24680", "s3", "s3@test", 4.0, 20);

        // Formula = (GPA/MAX_GPA) * 0.3 + (UNITS/MAX_UNITS) * 0.7
        // (0.7 * 10) + (0.3 * 3.0) = 7 + 0.9
        assertEquals(0.2716666667, s1.computePriority(), 1E-9);
        // (0.7 * 15) + (0.3 * 3.5) = 10.5 + 1.05
        assertEquals(0.3325, s2.computePriority(), 1E-9);
        // (0.7 * 20) + (0.3 * 4.0) = 1.2 + 14
        assertEquals(0.3933333333, s3.computePriority(), 1E-9);

        // Validate s3 > s2
        assertTrue(s3.computePriority() > s2.computePriority());
        // Validate s2 > s1
        assertTrue(s2.computePriority() > s1.computePriority());
        // Validate s3 > s1
        assertTrue(s3.computePriority() > s1.computePriority());
    }
}