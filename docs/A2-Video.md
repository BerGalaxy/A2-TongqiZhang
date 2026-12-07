# PROG2004 Assessment 2 - Five-Minute Code Speech

**Student:** TongqiZhang  
**Student ID:** 25259696  
**Project:** Terminal-based Theme Park Attraction and Visitor Management System  
**Target length:** 4:50 (hard stop 5:00)  
**Speaking pace:** 145 words per minute, about 675 spoken words  

## Timed speech

### 0:00 - 0:25
Good afternoon. My name is TongqiZhang, student ID 25259696. This is my Assessment 2 project: a terminal-based theme park attraction and visitor management system written in Java. It has fifteen source files and an eight-part demonstration. In the next five minutes, I will point to the code for the four object-oriented pillars and explain the collections I chose.

### 0:25 - 1:05

Encapsulation is the first pillar. In `Person`, the id, name and age are `private final`. They are validated once in the constructor: the id must contain digits only, the name must be a single line without a comma, and the age must be between 0 and 120. There are getters, but no setters. An object that exists is therefore always valid.

Equality is based on the runtime class and the id. If the id could change after a visitor was inserted into a `HashSet`, the hash code would change and the set would lose the visitor. Immutability protects that contract.

### 1:05 - 1:35

Inheritance removes duplication. `Visitor` and `Staff` both extend `Person`, so they inherit identity, validation, `equals` and `hashCode`, and the shared `toString` details. `Visitor` adds a ticket type and age ordering; `Staff` adds a position and inspection behaviour.

On the attraction side, `Ride` and `Show` extend the abstract `Attraction`. They inherit the waiting line, the history, the operator, the batch size, the cycle counter and the serving template. The subclasses only contribute their own run rule.

### 1:35 - 2:20

Polymorphism appears in two places. First, `performInspection` takes an `Inspectable`, not a `Ride` or a `Toilet`. The same method accepts either one, and at runtime the correct `beginInspection`, `recordInspectionResult` and `endInspection` execute.

Second, `Attraction.runCycle` is a `final` template method. It asks `canRun()`. `Ride` returns false when there is no operator, no visitor, or the ride is under inspection. `Show` returns true whenever an operator is present. One loop can therefore operate a mixed list of rides and shows.

### 2:20 - 2:55

Abstraction is what makes the model safe. `Person` is abstract because there is no generic person in the park. `Attraction` is abstract because a generic attraction is not one of the park's kinds. Its constructor is protected, and `canRun()` and `refusalReason()` are abstract, so every concrete attraction must supply a rule. You cannot write `new Attraction(...)`.

`Inspectable` is deliberately small: it contains only inspection operations, not queue or cycle methods. A toilet must be inspectable without pretending to be an attraction.

### 2:55 - 4:05

The waiting line is a `Queue<Visitor>` backed by `LinkedList`. It gives FIFO order, O(1) `offer` and `poll`, and no fixed capacity. An `ArrayList` would shift every element when removing from the front, and a `PriorityQueue` would order by priority instead of arrival.

The visit history is a `List<Visitor>` backed by `ArrayList`. Duplicates are allowed because the same visitor can ride twice, service order is preserved, and appending is O(1). A `HashSet` would remove the duplicate visits, which would make the seat count wrong.

For the whole park, `HashMap<String, Attraction>` gives O(1) lookup by id. A parallel `ArrayList` keeps registration order so reports are stable. `distinctVisitors` uses a `HashSet`: equality by class and id means the same person is counted once across all attractions.

For the second history order, I use a `Comparator` on name and ticket type. It never reads age, because `Comparable` already handles the age order. The history is copied before sorting, so a sorted view does not destroy service order.

### 4:05 - 4:40

Persistence is a typed CSV snapshot written with `try-with-resources`. The loader skips a bad line with its line number and keeps the rest, so one corrupt line cannot lose the whole park.

Concurrency uses a fixed thread pool and `invokeAll`. Each attraction runs its cycles in its own task, and the shared park total is updated through a `synchronized` method. The demo checks that the task sum, counter and history increase agree.

The demo ends with `39 passed, 0 failed`.

### 4:40 - 4:55 

Four OOP pillars, justified collections, tolerant persistence and a thread-safe park. My name is TongqiZhang, student ID 25259696. Thank you for watching.