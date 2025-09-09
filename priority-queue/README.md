# Priority Queue

**Name: Robert Rodarte**  
**Course: CS635**  
**Date: 9/8/2025**
---

## Design Choices

### OOP Principles

I utilize encapsulation to create my Student and Queue objects which allows me to hide fields and expose specific
methods. I also utilize abstraction with a Queue API implementing methods like add, removeHighest, view... etc. I began
the design of the application with OOP Analysis and OOP Design to establish a structured approach to implement the
Priority Queue. This made it easy to visualize the abstraction, like the Queue API, and understand how different
components would work together. It also helped visualize what attributes needed to be private or public. Using an
initial layout of the OOP Analysis and Design process, I was able to refine it as I built the application. Below is the
final OOP Analysis and Design process, showing the structure of my Priority Queue.

#### OOP Analysis

1. Identify Objects
    1. Student
    2. Queue
2. Define Relationships
    1. Queue holds Student objects
3. Determine Attributes and Methods
    1. Student
        1. Defined as a record since class is immutable.
        2. Attributes: RED ID, Name, Email, GPA, Units Taken, Priority
        3. Methods: computePriority()
    2. Queue
        1. Attributes: List of Students
        2. Methods: add(), removeHighest(), view(), getTopPriority(), parent(), leftChild(), rightChild(), siftUp(),
           siftDown(), swap(), isHigher()

#### OOP Design

1. Class Diagram

```
----------------------- 
        Student
----------------------- 
- redId: str
- name: str
- email: str
- gpa: double
- unitsTaken: int
-----------------------
+ computePriority()

-----------------------
        Queue
----------------------- 
- heap: ArrayList<Student>
-----------------------
- parent()
- leftChild()
- rightChild()
- isHigher()
- swap()
- siftUp()
- siftDown()
+ add()
+ removeHighest()
+ getTopPriority()
+ view()
```

1. Interaction Diagram
    - User can call add() to add Student objects to queue
    - User can call getTopPriority() which returns the highest priority student
    - User can call removeHighest() and remove the highest priority student
    - User can call view() to see the queue in priority order
2. Implementation Considerations

```
Student student1 = new Student(red_id, name, email, gpa, units_taken)
Student student2 = new Student(red_id, name, email, gpa, units_taken)
Student student3 = new Student(red_id, name, email, gpa, units_taken)

Queue queue = new Queue();

queue.add(student1)
queue.add(student2)
queue.add(student3)
queue.getHighest()
queue.view()

queue.remove()
queue.getHighest()
queue.view()
```

### Max Binary Heap

I stumbled across a binary heap when looking up how to design a priority
queue from https://www.geeksforgeeks.org/dsa/priority-queue-set-1-introduction/.
A binary heap is a common method to implement a priority queue and is
time complexity O(log n) for insert and remove, which meets assignment
requirements. Although arrays and linked list can be O(1) for insert or
remove, a binary heap beats these implementations because both either
have O(n) for insert or remove, which is worse than O(log n). Binary
heaps can either be minimums or maximums, however I chose a max binary
heap because the student at the root must be the highest priority.

### Viewing Queue in Priority Order

I had come to the realization that a binary heap will not always be in
priority order. To list all students in true priority order, without
modifying the original heap, I use a temporary heap:

1. Clone the heap into a temporary heap ```(temp)``` and create an empty output list ```(out)```.
2. Repeat the following until ```temp``` is empty:
    - Take the root student (highest priority) from ```temp``` and append to ```out```.
    - In ```temp```, replace the root student with the last element and remove the last slot.
    - Sift down the new root to restore the highest priority in ```temp```.
3. Print the students in ```out```, which are now in descending order.

### Priority Calculation

To calculate the priority of each student based off the GPA and units
I decided to normalize the priority between 0 and 1. Without normalization,
units (0-150) would overwhelm GPA (0-4.0) so that 70/30% would not actually reflect
those weights. Normalizing GPA and units makes the weighing fair so that 70/30% is
taken on the same scale for each (0-1).

```
Priority = ((GPA / MAX_GPA) * 0.3) + ((UNITS / MAX_UNITS) * 0.7)
```

### Unit Tests

I have unit testing for the following objects:

**Student**

1. Validate null and empty strings for red ID, name, and email throw errors.
2. Validate GPA and units not within minimum and maximum values throw errors.
3. Validate that computePriority returns the correct calculations.

**StudentPriorityQueue**

1. Validate that a new queue is empty.
2. Validate add() and removeHighest() functionality. (Note: Uses view() which validates view() functionality indirectly)
3. Validate getTopPriority() functionality.