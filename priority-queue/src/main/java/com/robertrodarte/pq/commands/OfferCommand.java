package com.robertrodarte.pq.commands;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.classes.StudentPriorityQueue;
import com.robertrodarte.pq.interfaces.QueueCommand;

import java.util.Objects;

public class OfferCommand implements QueueCommand {
    private final StudentPriorityQueue queue;
    private final Student student;
    // Used to track if command was executed
    private boolean added;

    /**
     * Constructor to use offer commands
     *
     * @param queue   Queue to add or remove students from
     * @param student Student to add or remove
     */
    public OfferCommand(StudentPriorityQueue queue, Student student) {
        this.queue = Objects.requireNonNull(queue);
        this.student = Objects.requireNonNull(student);
    }

    /**
     * Add student to queue
     */
    @Override
    public void execute() {
        added = queue.offer(student);
    }

    /**
     * Remove student from queue
     */
    @Override
    public void undo() {
        // Validate we have executed a command before undoing
        if (!added) {
            return;
        }
        // Remove student that was added
        queue.remove(student);
    }
}
