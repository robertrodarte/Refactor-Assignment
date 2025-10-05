package com.robertrodarte.pq;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.classes.StudentPriorityQueue;
import com.robertrodarte.pq.strategies.byGpaAndUnits;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StudentQueueTest {
    @Test
    void validateQueueEmpty() {
        // Create new queue
        StudentPriorityQueue q = new StudentPriorityQueue(new byGpaAndUnits());

        // View queue
        System.out.println("[INFO] Validating empty queue...");
        List<Student> queue = q.view();

        // Validate queue is empty
        assertEquals(0, queue.size());
    }

    @Test
    void validateAddAndRemove() {
        // Create queue
        StudentPriorityQueue q = new StudentPriorityQueue(new byGpaAndUnits());

        // Create students
        Student s1 = new Student("12345", "s1", "s1@test", 4.0, 20);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("02468", "s3", "s3@test", 3.0, 10);

        // Add students to queue
        q.add(s1);
        q.add(s2);
        q.add(s3);

        // Get the queue (Returns an ordered queue)
        System.out.println("[INFO] Validating Add...");
        List<Student> addQueue = q.view();

        // Validate queue size
        assertEquals(3, addQueue.size());
        // Validate s1 is in queue
        assertEquals(s1, addQueue.get(0));
        // Validate s2 is in queue
        assertEquals(s2, addQueue.get(1));
        // Validate s3 is in queue
        assertEquals(s3, addQueue.get(2));

        // Remove highest priority student (s1)
        q.poll();

        // Get the queue (Returns an ordered queue)
        System.out.println("[INFO] Validating Remove...");
        List<Student> rmQueue = q.view();

        // Validate queue size decreased
        assertEquals(2, rmQueue.size());
        // Validate s2 is now top
        assertEquals(s2, rmQueue.get(0));
        // Validate s3 is second in queue
        assertEquals(s3, rmQueue.get(1));
    }

    // Test getTop
    @Test
    void validateGetHighestPriority() {
        // Create queue
        StudentPriorityQueue q = new StudentPriorityQueue(new byGpaAndUnits());

        // Create students
        Student s1 = new Student("12345", "s1", "s1@test", 4.0, 20);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("02468", "s3", "s3@test", 3.0, 10);

        // Add students to queue
        q.add(s1);
        q.add(s2);
        q.add(s3);

        // Validate highest is s1
        assertEquals(s1, q.peek());
    }

    @Test
    void validateIterator() {
        // Create queue
        StudentPriorityQueue q = new StudentPriorityQueue(new byGpaAndUnits());

        // Create students
        Student s1 = new Student("12345", "s1", "s1@test", 4.0, 20);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("02468", "s3", "s3@test", 3.0, 10);

        // Add students to queue
        q.add(s1);
        q.add(s2);
        q.add(s3);

        // Test iterator
        Iterator<Student> iterator = q.iterator();
        assertTrue(iterator.hasNext());
        assertEquals(s1, iterator.next());
        iterator.remove();

        assertTrue(iterator.hasNext());
        assertEquals(s2, iterator.next());
        iterator.remove();

        assertTrue(iterator.hasNext());
        assertEquals(s3, iterator.next());
        iterator.remove();

        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, () -> iterator.next());
        assertThrows(IllegalStateException.class, () -> iterator.remove());
    }
}