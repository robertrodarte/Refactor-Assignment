package com.robertrodarte.pq.commands;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.classes.StudentPriorityQueue;
import com.robertrodarte.pq.interfaces.QueueCommand;

import java.util.Objects;

public class PollCommand implements QueueCommand {
    private final StudentPriorityQueue queue;
    private Student removed;

    /**
     * Constructor to create a poll command
     *
     * @param queue Queue to poll from
     */
    public PollCommand(StudentPriorityQueue queue) {
        this.queue = Objects.requireNonNull(queue);
    }

    /**
     * Poll from the queue
     */
    @Override
    public void execute() {
        removed = queue.poll();
    }

    /**
     * Put the student back in the queue
     */
    @Override
    public void undo() {
        if (removed != null) {
            queue.offer(removed);
        }
    }
}
