package com.robertrodarte.pq;

import com.robertrodarte.pq.classes.Student;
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
}