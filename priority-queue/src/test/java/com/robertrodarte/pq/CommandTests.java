package com.robertrodarte.pq;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.classes.StudentPriorityQueue;
import com.robertrodarte.pq.commands.*;
import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;
import com.robertrodarte.pq.strategies.byGpaAndUnits;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CommandTests {
    @Test
    public void CreateOfferPollUndoTests() {
        // Create comparator strategy
        StudentPriorityStrategy strategy = new byGpaAndUnits();

        // Create command manager and holder
        CommandManager cm = new CommandManager();
        QueueHolder holder = new QueueHolder();

        // Create students
        Student s1 = new Student("12345", "s1", "s1@test", 4.0, 20);
        Student s2 = new Student("67890", "s2", "s2@test", 3.5, 15);
        Student s3 = new Student("02468", "s3", "s3@test", 3.0, 10);

        // Test undo with no history
        assertFalse(cm.undo());

        // Test create queue
        cm.perform(new CreateQueueCommand(holder, strategy));
        StudentPriorityQueue queue = holder.queue;
        assertEquals(0, queue.size());

        // Test offer
        cm.perform(new OfferCommand(queue, s1));
        cm.perform(new OfferCommand(queue, s2));
        cm.perform(new OfferCommand(queue, s3));
        assertEquals(3, queue.size());

        // Test poll
        cm.perform(new PollCommand(queue));
        cm.perform(new PollCommand(queue));
        assertEquals(1, queue.size());

        // Test undo
        assertTrue(cm.undo());
        assertEquals(2, queue.size());

        // Test undo again
        assertTrue(cm.undo());
        assertEquals(3, queue.size());

        // Test null args on poll command
        assertThrows(NullPointerException.class, () -> new PollCommand(null));

        // Test null args on create queue command
        assertThrows(NullPointerException.class, () -> new CreateQueueCommand(null, strategy));
        assertThrows(NullPointerException.class, () -> new CreateQueueCommand(holder, null));

        // Test null args on offer command
        assertThrows(NullPointerException.class, () -> new OfferCommand(null, s1));
        assertThrows(NullPointerException.class, () -> new OfferCommand(queue, null));
    }
}
