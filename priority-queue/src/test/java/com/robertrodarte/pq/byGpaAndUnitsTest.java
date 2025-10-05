package com.robertrodarte.pq;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;
import com.robertrodarte.pq.strategies.byGpaAndUnits;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class byGpaAndUnitsTest {
    @Test
    void ValidatePriority() {
        // Create strategy
        StudentPriorityStrategy strat = new byGpaAndUnits();

        // Create student
        Student s1 = new Student("12345", "s1", "s1@test", 3.0, 10);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("24680", "s3", "s3@test", 4.0, 20);

        // Formula = (GPA/MAX_GPA) * 0.3 + (UNITS/MAX_UNITS) * 0.7
        assertEquals(0.2716666667, strat.computePriority(s1), 1E-9);
        assertEquals(0.3325, strat.computePriority(s2), 1E-9);
        assertEquals(0.3933333333, strat.computePriority(s3), 1E-9);
    }

    @Test
    void ValidateCompare() {
        // Create strategy
        StudentPriorityStrategy strat = new byGpaAndUnits();

        // Create student
        Student s1 = new Student("12345", "s1", "s1@test", 3.0, 10);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("24680", "s3", "s3@test", 4.0, 20);

        // Validate s3 > s2
        assertTrue(strat.compare(strat.computePriority(s3), strat.computePriority(s2)));
        // Validate s2 > s1
        assertTrue(strat.compare(strat.computePriority(s2), strat.computePriority(s1)));
        // Validate s3 > s1
        assertTrue(strat.compare(strat.computePriority(s3), strat.computePriority(s1)));
    }
}
