package com.robertrodarte.pq.classes;

import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;

import java.util.*;

public final class StudentPriorityQueue extends AbstractQueue<Student> {
    // Create heap
    private final ArrayList<Student> heap = new ArrayList<>();
    // Strategy to determine ordering of queue
    private final StudentPriorityStrategy strategy;
    // Keeps track of when heap is modified
    private int modCount = 0;

    public StudentPriorityQueue(StudentPriorityStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    // =================================================================================================================
    // Queue API Methods
    // =================================================================================================================

    /**
     * Add a student to the heap
     *
     * @param s Student to add to heap
     */
    @Override
    public boolean offer(Student s) {
        // Validation
        if (s == null) {
            throw new NullPointerException("Student is null");
        }

        // Add student to queue
        heap.add(s);

        // Sift up node
        siftUp(heap.size() - 1);

        // Update queue modified count
        modCount++;

        return true;
    }

    /**
     * Remove the highest priority student from queue
     */
    @Override
    public Student poll() {
        // Validation
        if (heap.isEmpty()) {
            return null;
        }

        // Get head of queue
        Student head = heap.get(0);

        // Remove last element to move to the head and sift
        removeAt(0);

        // Return head of queue
        return head;
    }

    /**
     * Get the highest priority student
     *
     * @return Highest priority student
     */
    @Override
    public Student peek() {
        // Validate and return head of queue
        return heap.isEmpty() ? null : heap.get(0);
    }

    /**
     * Creates an iterator for the student queue
     *
     * @return an iterator for the student queue
     */
    @Override
    public Iterator<Student> iterator() {
        return new HeapIterator();
    }

    /**
     * Get the size of the heap
     *
     * @return Size of the heap
     */
    @Override
    public int size() {
        return heap.size();
    }

    /**
     * Produce a snapshot of the elements in the heap
     *
     * @return A snapshot of elements
     */
    @Override
    public Object[] toArray() {
        return view().toArray();
    }

    /**
     * Produce a string of the elements in the heap
     *
     * @return A human-readable string of heap
     */
    @Override
    public String toString() {
        return view().toString();
    }

    // =================================================================================================================
    // Helper and Convenience Methods
    // =================================================================================================================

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
     * Computes priority of a student
     *
     * @param s Student to compute priority for
     * @return The students priority
     */
    private double computePriority(Student s) {
        return strategy.computePriority(s);
    }

    /**
     * Compare Student "a" to Student "b" and determine order
     *
     * @param a Student "a"
     * @param b Student "b"
     * @return True if order is met. False otherwise.
     */
    private boolean compare(Student a, Student b) {
        return strategy.compare(computePriority(a), computePriority(b));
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
            if (compare(heap.get(i), heap.get(p))) {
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
            if (l < n && compare(heap.get(l), heap.get(best))) {
                best = l;
            }
            if (r < n && compare(heap.get(r), heap.get(best))) {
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
     * Remove element at index i
     *
     * @param i Index of element to remove
     */
    private void removeAt(int i) {
        // Get index of last element
        int last = heap.size() - 1;

        // Swap elements in the heap
        swap(heap, i, last);

        // Remove the last element
        heap.remove(last);

        // If heap has multiple elements, sift down the element to order
        if (i < heap.size()) {
            siftDown(heap, i);
            // If element doesn't move, sift up
            siftUp(i);
        }

        // Update queue modified count
        modCount++;
    }

    /**
     * View the entire queue in priority order
     */
    public List<Student> view() {
        // Create a copy of the heap for safety
        ArrayList<Student> copy = new ArrayList<>(heap);
        List<Student> ordered = new ArrayList<>(copy.size());

        // Check is queue is empty
        if (copy.isEmpty()) {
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

        // Return the queue
        return ordered;
    }

    // =================================================================================================================
    // Iterable Class and Methods
    // =================================================================================================================

    /**
     * Iterator class to iterate over student heap in storage order
     */
    private final class HeapIterator implements Iterator<Student> {
        private int cursor = 0;
        private int lastReturned = -1;
        private int expectedModCount = modCount;

        /**
         * Determine if queue has more elements
         *
         * @return True if more elements, False otherwise
         */
        @Override
        public boolean hasNext() {
            return cursor < heap.size();
        }

        /**
         * Get the next element in the queue
         *
         * @return Next element in the queue
         */
        @Override
        public Student next() {
            // Check for changes
            checkModification();

            // If we have reached end of queue, throw error
            if (cursor >= heap.size()) {
                throw new NoSuchElementException();
            }

            // Update our last returned index
            lastReturned = cursor;

            // Return the next element in the queue
            return heap.get(cursor++);
        }

        /**
         * Removes the last element returned by next()
         */
        @Override
        public void remove() {
            // Validation
            if (lastReturned < 0) {
                throw new IllegalStateException("next() not called or already removed");
            }

            // Check for modifications in the queue
            checkModification();

            // Remove the element from the queue and reorder
            StudentPriorityQueue.this.removeAt(lastReturned);

            // Move cursor to the removed element so we don't skip another element after removal
            cursor = lastReturned;

            // Reset since last element was removed
            lastReturned = -1;

            // Update expected mod count since we modified queue
            expectedModCount = modCount;
        }

        /**
         * Checks for modifications in the queue
         */
        private void checkModification() {
            if (expectedModCount != modCount) {
                throw new ConcurrentModificationException();
            }
        }
    }
}
