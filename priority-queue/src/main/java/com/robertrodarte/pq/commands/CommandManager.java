package com.robertrodarte.pq.commands;

import com.robertrodarte.pq.interfaces.QueueCommand;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandManager {
    // Used to store command history
    private final Deque<QueueCommand> history = new ArrayDeque<>();

    /**
     * Performs a command's execute method
     *
     * @param c Command to perform execute method
     */
    public void perform(QueueCommand c) {
        c.execute();
        // Save the command in need of undo
        history.push(c);
    }

    /**
     * Executes undo commands
     *
     * @return True if successful, false otherwise
     */
    public boolean undo() {
        // Ensure there is history to go back to
        if (history.isEmpty()) {
            return false;
        }

        // Grab last command and execute undo
        history.pop().undo();
        return true;
    }
}
