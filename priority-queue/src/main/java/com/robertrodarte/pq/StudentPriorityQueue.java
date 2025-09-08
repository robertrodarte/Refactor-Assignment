package com.robertrodarte.pq;

import java.util.ArrayList;
import java.util.List;

public final class StudentPriorityQueue {
    // Create heap
    private final ArrayList<Student> heap = new ArrayList<Student>();

    /**
     * Find the index of parent node
     *
     * @param i Index to get parent node for
     * @return Index of parent node
     */
    private static int parent(int i) {
        return (i - 1) / 2;
    }

    /**
     * Find the index of left child
     *
     * @param i Index to get child node for
     * @return Index of left child
     */
    private static int leftChild(int i) {
        return 2 * i + 1;
    }

    /**
     * Find the index of right child
     *
     * @param i Index to get child node for
     * @return Index of right child
     */
    private static int rightChild(int i) {
        return 2 * i + 2;
    }

    /**
     * Determine if Student "a" is greater than Student "b"
     *
     * @param a Student "a"
     * @param b Student "b"
     * @return True if Student "a" is greater than Student "b". False otherwise.
     */
    private static boolean isHigher(Student a, Student b) {
        return a.computePriority() > b.computePriority();
    }

    /**
     * Swap two items in a specific heap
     *
     * @param heap Heap to swap items in
     * @param i    First item
     * @param j    Second item
     */
    private void swap(ArrayList<Student> heap, int i, int j) {
        // Store i
        Student temp = heap.get(i);
        // Move j to i
        heap.set(i, heap.get(j));
        // Move i to j
        heap.set(j, temp);
    }

    /**
     * Handles logic of moving node up tree
     *
     * @param i Index of node to handle
     */
    private void siftUp(int i) {
        while (i > 0) {
            // Get parent of current index
            int p = parent(i);
            // If current index is greater than parent
            if (isHigher(heap.get(i), heap.get(p))) {
                // Swap current index and parent
                swap(heap, i, p);
                // Set current index to parent index
                i = p;
            } else {
                // Index in correct spot
                break;
            }
        }
    }

    /**
     * Handles logic of moving node down tree for specific heap
     *
     * @param heap Heap to sift through
     * @param i    Index of node to handle
     */
    private void siftDown(ArrayList<Student> heap, int i) {
        // Get spot of the end of the heap
        int n = heap.size();
        while (true) {
            // Get left child and right child index
            int l = leftChild(i), r = rightChild(i);
            // Assume parent is already best
            int best = i;

            // Ensure child exists. If child is higher priority than current best, set best to child.
            if (l < n && isHigher(heap.get(l), heap.get(best))) {
                best = l;
            }
            if (r < n && isHigher(heap.get(r), heap.get(best))) {
                best = r;
            }

            // If best changed
            if (best != i) {
                // Swap current index with new best
                swap(heap, i, best);
                // Set current index to index of new best
                i = best;
            } else {
                // Otherwise, index in correct spot
                break;
            }
        }
    }

    /**
     * Add a student to the heap
     *
     * @param student Student to add to heap
     */
    public void add(Student student) {
        System.out.println("Adding student: " + student.name());

        // Add student to queue
        heap.add(student);

        // Sift up node
        siftUp(heap.size() - 1);
    }

    /**
     * Remove the highest priority student from queue
     */
    public void removeHighest() {
        if (heap.isEmpty()) {
            throw new IllegalArgumentException("Queue is empty");
        }

        // Get index of last student
        int end = heap.size() - 1;

        // Get top priority
        Student top = heap.get(0);
        System.out.println("Removing highest student: " + top.name());

        // If there is one student only
        if (end == 0) {
            // Remove and no need to sift
            heap.remove(end);
            return;
        }

        // Move last node to top of tree
        heap.set(0, heap.remove(end));
        // Sift down node
        siftDown(heap, 0);
    }

    /**
     * View the entire queue in priority order
     */
    public List<Student> view() {
        // Create a copy of the heap for safety
        ArrayList<Student> copy = new ArrayList<Student>(heap);
        List<Student> ordered = new ArrayList<Student>(copy.size());

        // Check is queue is empty
        if (copy.isEmpty()) {
            System.out.println("Queue is empty");
            return ordered;
        }

        while (!copy.isEmpty()) {
            // Get size of current copy
            int last = copy.size() - 1;
            // Get the highest
            Student top = copy.get(0);
            // Add highest to return list
            ordered.add(top);
            // If copy has one more element
            if (last == 0) {
                // Remove the last element
                copy.remove(last);
                // Break the loop
                break;
            }
            // Otherwise, move last element to top and sift
            copy.set(0, copy.remove(last));
            siftDown(copy, 0);
        }

        // Print the queue in priority order
        System.out.println("Printing queue in priority order: ");
        for (Student student : ordered) {
            System.out.println("RedID: " + student.redId() + ", Name: " + student.name());
        }

        // Return the queue
        return ordered;
    }

    /**
     * Get the highest priority student
     *
     * @return Highest priority student
     */
    public Student getTopPriority() {
        if (heap.isEmpty()) {
            throw new IllegalArgumentException("Queue is empty");
        }
        Student top = heap.get(0);
        // Return highest priority
        System.out.println("Getting top priority: " + top.name());
        return top;
    }
}
