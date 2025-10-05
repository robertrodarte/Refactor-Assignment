package com.robertrodarte.pq;

import com.robertrodarte.pq.classes.Student;
import com.robertrodarte.pq.commands.*;
import com.robertrodarte.pq.interfaces.StudentPriorityStrategy;
import com.robertrodarte.pq.strategies.byGpaAndUnits;

import java.util.Iterator;

public class Main {
    public static void main(String[] args) {
        // Create holder to reference a single queue
        QueueHolder holder = new QueueHolder();

        // Create command manager
        CommandManager commandManager = new CommandManager();

        // Create comparator strategy to use
        StudentPriorityStrategy byGpaAndUnits = new byGpaAndUnits();

        // Create students
        Student robert = new Student("12345", "Robert", "rrodarte7899@sdsu.edu", 4.0, 12);
        Student renzo = new Student("67890", "Renzo", "rfranzen8063@sdsu.edu", 4.0, 14);
        Student steven = new Student("11223", "Steven", "solvera4521@sdsu.edu", 4.0, 16);

        // Create queue
        commandManager.perform(new CreateQueueCommand(holder, byGpaAndUnits));

        // Add students to queue
        commandManager.perform(new OfferCommand(holder.queue, robert));
        commandManager.perform(new OfferCommand(holder.queue, renzo));
        commandManager.perform(new OfferCommand(holder.queue, steven));

        // Get the queue in priority order using iterator
        Iterator<Student> iterator = holder.queue.view().iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }

        System.out.println("After 3 offers...\n");

        // Show the name of student on top of the queue
        System.out.println("Printing head: " + holder.queue.peek().name() + "\n");

        // Remove highest priority student
        commandManager.perform(new PollCommand(holder.queue));
        commandManager.perform(new PollCommand(holder.queue));

        // View the queue in priority order using iterator
        iterator = holder.queue.view().iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
        System.out.println("After 2 polls...\n");

        // Undo a poll
        commandManager.undo();
        // View the queue in priority order using iterator
        iterator = holder.queue.view().iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
        System.out.println("After an undo (Undoing last polled student)...\n");


        // Undo a poll
        commandManager.undo();
        // View the queue in priority order using iterator
        iterator = holder.queue.view().iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
        System.out.println("After another undo (Undoing both polled student)...\n");
    }
}