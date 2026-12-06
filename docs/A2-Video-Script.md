### Core English Key Points

#### Requirements

- Target length: 4:50, hard stop 5:00
- Speaking pace: 145 words per minute, about 680 spoken words
- Format: screen recording with voice-over
- Project: terminal-only Java theme park attraction and visitor management system

#### Pre-recording checklist

1. Open the project in the IDE with `src` expanded, set editor font to at least 18 pt.
2. Close the browser, chat windows and notifications.
3. Run `java -cp out AssignmentTwo demo` once; keep terminal output ready, last line should read `DEMONSTRATION COMPLETE: 39 passed, 0 failed`.
4. Rehearse the transitions once. Do not read Javadoc; point at the code and explain design decisions.
5. Keep a visible timer. If you reach 4:40, shorten the persistence section first rather than rushing the four pillars.

#### Timed Script Core

0:00-0:20 Opening: Introduce yourself and the project, an eight-part demonstration plus management console. The five-minute walkthrough will cover the four OOP pillars and the chosen collections.

0:20-1:00 Encapsulation: In `Person`, id, name and age are `private final`. They are validated once in the constructor: id contains digits only, name is a single line without a comma, age ranges 0 to 120. Getters exist but no setters, so every existing object is always valid. Equality is based on runtime class and id; if the id changed after a visitor was inserted into a `HashSet`, the hash code would change and the set would lose the visitor, and immutability protects that contract.

1:00-1:30 Inheritance: `Visitor` and `Staff` both extend `Person`, inheriting identity, validation, `equals`/`hashCode` and shared `toString` details. `Visitor` adds ticket type and age ordering; `Staff` adds position and inspection behaviour. On the attraction side, `Ride` and `Show` extend the abstract `Attraction`, inheriting waiting line, history, operator, batch size, cycle counter and serving template; subclasses only contribute their own run rule.

1:30-2:15 Polymorphism: The first case: `performInspection` takes an `Inspectable` type, not a concrete `Ride` or `Toilet`. The same method accepts either, and the runtime runs the correct `beginInspection`, `recordInspectionResult` and `endInspection` methods. The second case: `Attraction.runCycle` is a `final` template method that calls `canRun()`. `Ride` returns false when there is no operator, no visitor, or the ride is under inspection; `Show` returns true whenever an operator is present. The caller sees only `Attraction`, so one loop can operate a mixed list of rides and shows.

2:15-2:50 Abstraction: `Person` is abstract because there is no generic person in the park. `Attraction` is abstract because a generic attraction is not one of the park's kinds; its constructor is protected, and `canRun()` and `refusalReason()` are abstract, so every concrete attraction must supply a rule, and you cannot write `new Attraction(...)`. `Inspectable` is a small interface holding only inspection operations, no queue or cycle methods. A toilet must be inspectable without pretending to be an attraction, which follows interface segregation.

2:50-4:00 Collections: The waiting line is a `Queue<Visitor>` backed by `LinkedList`, giving FIFO order, O(1) `offer` and `poll`, and no fixed capacity. An `ArrayList` would shift every element when removing from the front; a `PriorityQueue` would order by priority instead of arrival. The visit history is a `List<Visitor>` backed by `ArrayList`. Duplicates are allowed because the same visitor can ride twice, service order is preserved, and appending is O(1). A `HashSet` would remove duplicate visits and make the seat count wrong. For the whole park, `HashMap<String, Attraction>` gives O(1) lookup by id, and a parallel `ArrayList` keeps registration order for stable reports. `distinctVisitors` uses a `HashSet`: equality by class and id means the same person is counted once across all attractions. For the second history order, a `Comparator` sorts by name and ticket type, and never reads age because `Comparable` already handles age order. The history is copied before sorting, so the sorted display view does not destroy the real service order.

4:00-4:35 Persistence and Concurrency: Persistence uses a typed CSV snapshot written with try-with-resources. The loader skips a bad line with its line number and keeps the rest, so one corrupt line cannot lose the whole park. Concurrency uses a fixed thread pool and `invokeAll`. Each attraction runs its cycles in its own task, and the shared park total is updated through a `synchronized` method. The demonstration verifies task sum, park counter and history increase all agree. The full demonstration ends with `39 passed, 0 failed`.

4:35-4:50 Close: Summarize: four OOP pillars, justified collections, tolerant persistence, thread-safe park, then thank the audience.

#### Code Map Key Locations

- Encapsulation: `Person.java`, fields 27-29, constructor 40-44, `equals` 92-101
- Inheritance: `Visitor.java`, `Staff.java`, class declarations lines 17 and 18; `Attraction.java`, class line 24, shared fields 37-40
- Polymorphism: `Staff.java`, `performInspection` 117-138; `Attraction.java`, `runCycle` 340-346, `serveBatch` 354-384; `Ride.java`, `Show.java`, `canRun` line 34 and line 29
- Abstraction: `Person.java`, `Attraction.java`, abstract declarations lines 13 and 24; `Inspectable.java`, interface line 13
- Queue: `Attraction.java`, field line 37, constructor line 63
- History list: `Attraction.java`, field line 40, constructor line 64
- Park indexes: `Park.java`, maps 45-50
- Distinct visitors: `Park.java`, `distinctVisitors` 570-583
- Second ordering: `NameTicketComparator.java`, class line 14
- History display: `Attraction.java`, `displayHistoryByNameThenTicket` line 284
- File I/O: `ParkStorage.java`, `save` 54, try-with-resources line 71, `load` 170
- Concurrency: `Park.java`, `runAllConcurrently` 622, `recordVisitorsServed` 602

#### Delivery Notes

- If you speak faster than rehearsal, pause briefly after each code section instead of adding new content.
- Do not explain every method; the rubric rewards justified design choices.
- Keep the terminal result visible for at least five seconds.
- Upload the video to your SCU OneDrive and test the share link in a private browser window.
- Target 4:50; the hard limit is 5:00.