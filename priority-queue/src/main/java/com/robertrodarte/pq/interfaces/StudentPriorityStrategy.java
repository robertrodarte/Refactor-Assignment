package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.classes.Student;

public interface StudentPriorityStrategy {
    /**
     * Computes priority of a student
     *
     * @param s Student to compute priority for
     * @return The students priority
     */
    double computePriority(Student s);

    /**
     * Compares priority of Student "a" to Student "b"
     *
     * @param a Priority of first student
     * @param b Priority of second student
     * @return True if condition is met, False otherwise
     */
    boolean compare(double a, double b);
}
