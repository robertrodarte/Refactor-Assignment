package com.robertrodarte.pq.strategies;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;

public class byGpaAndUnits implements StudentPriorityStrategy {
    // Constants to compute priority
    private static final double MAX_GPA = 4.0;
    private static final int MAX_UNITS = 150; // For priority normalization
    private static final double NORM_VAL = 1.0; // For priority normalization
    private static final double UNITS_FRACTION = 0.7;
    private static final double GPA_FRACTION = 0.3;

    /**
     * Compute priority using GPA and Units
     *
     * @param s Student to compute priority for
     * @return Priority of student between 0 and 1
     */
    @Override
    public double computePriority(Student s) {
        // Normalize values between 0 and 1
        double unitScore = Math.min(NORM_VAL, (s.unitsTaken() / (double) MAX_UNITS));
        double gpaScore = Math.min(NORM_VAL, (s.gpa() / MAX_GPA));

        // Return priority value based off percentages
        return (unitScore * UNITS_FRACTION) + (gpaScore * GPA_FRACTION);
    }

    /**
     * Compare priorities of Student a and Student b
     *
     * @param a Priority of first student
     * @param b Priority of second student
     * @return True is Student "a" is higher priority than Student "b"
     */
    @Override
    public boolean compare(double a, double b) {
        return (a > b);
    }
}
