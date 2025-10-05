package com.robertrodarte.pq.commands;

import com.robertrodarte.pq.classes.StudentPriorityQueue;
import com.robertrodarte.pq.interfaces.QueueCommand;
import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;

import java.util.Objects;

public class CreateQueueCommand implements QueueCommand {
    // Holds the queue in use
    private final QueueHolder holder;
    // Used to create a new queue
    private final StudentPriorityStrategy strategy;
    // Holds the previous queue
    private StudentPriorityQueue previous;

    /**
     * Constructor for creating a queue command
     *
     * @param holder   Holds current queue
     * @param strategy Comparator strategy to use for new queues
     */
    public CreateQueueCommand(QueueHolder holder, StudentPriorityStrategy strategy) {
        this.holder = Objects.requireNonNull(holder);
        this.strategy = Objects.requireNonNull(strategy);
    }

    /**
     * Execute creating a new queue
     */
    @Override
    public void execute() {
        previous = holder.queue;
        holder.queue = new StudentPriorityQueue(strategy);
    }

    /**
     * Undo the new queue and revert to the previous queue
     */
    @Override
    public void undo() {
        holder.queue = previous;
    }
}
