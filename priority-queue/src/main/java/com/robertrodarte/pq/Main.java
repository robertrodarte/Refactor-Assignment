package com.robertrodarte.pq;

import com.robertrodarte.pq.Student;
import com.robertrodarte.pq.StudentPriorityQueue;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Create students
        Student robert = new Student("12345", "Robert", "rrodarte7899@sdsu.edu", 4.0, 12);
        Student renzo = new Student("67890", "Renzo", "rfranzen8063@sdsu.edu", 4.0, 14);
        Student steven = new Student("11223", "Steven", "solvera4521@sdsu.edu", 4.0, 16);

        // Create queue
        StudentPriorityQueue queue = new StudentPriorityQueue();

        // Add students to queue
        queue.add(robert);
        queue.add(renzo);
        queue.add(steven);

        // Get the queue in priority order
        List<Student> view = queue.view();

        // Show the name of student on top of the queue
        System.out.println("Top: " + queue.getTopPriority().name());

        // Remove highest priority student
        queue.removeHighest();
        // View the queue in priority order
        queue.view();
        // Remove highest priority student again
        queue.removeHighest();
        // View the queue in priority order
        queue.view();
    }
}