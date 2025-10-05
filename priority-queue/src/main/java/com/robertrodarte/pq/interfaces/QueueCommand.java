package com.robertrodarte.pq.interfaces;

public interface QueueCommand {
    /**
     * An execute command
     */
    void execute();

    /**
     * An undo command
     */
    void undo();
}

