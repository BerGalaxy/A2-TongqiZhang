# PROG2004 Assessment 2 - Design Ideas

> **Project:** Theme Park Attraction and Visitor Management System  
> **Author:** Tongqi Zhang (25259696)  
> **Version:** Terminal Edition 1.0  
> **Scope:** pure Java terminal application; no web layer, no database, no third-party library  
> **Document language:** English

---

## 1. Final Form and Design Goals

The final program is a **pure Java terminal application**. It contains no HTML, CSS or JavaScript, and it does not depend on a browser, a web server, a database or an external library.

The program can be started in four ways:

| Mode | Command | Purpose |
|---|---|---|
| Start menu | `java -cp out AssignmentTwo` | Choose the console, the eight-part demo or the saved report |
| Management console | `java -cp out AssignmentTwo manage` | Add, remove, queue, run, inspect, save and load from a terminal menu |
| Eight-part demonstration | `java -cp out AssignmentTwo demo` | Run the eight assessment parts in order and print assertions |
| Saved-park report | `java -cp out AssignmentTwo report` | Print a read-only report from `data/park-data.txt` |

The design has four goals:

1. **Cover all eight parts**: people, attractions, waiting line, history, operation, park management, persistence and concurrency.
2. **Provide a usable program**: the terminal console can add and remove records, queue visitors, run cycles, inspect facilities, save and load. It is not only a scripted text dump.
3. **Provide database-like behaviour without a database**: primary keys, indexes, referential integrity, an audit trail, snapshots and tolerant recovery.
4. **Stay inside the unit scope**: the Java side uses only the concepts taught in Modules 3-6. It avoids databases, web frameworks, streams, lambdas, records, NIO and external libraries.

---

## 2. Requirements

### 2.1 The Eight Parts

| Part | Core requirement | Implementation |
|---|---|---|
| 1 People | Staff and visitors; numeric id, name and age; role-specific data; age ordering; read-only access; meaningful printing; overloaded constructors; identity; `Comparable` | `Person`, `Visitor`, `Staff` |
| 2 Attractions | Shared state; different Ride/Show rules; no generic attraction; inspection contract; closed during inspection; operator association | `Attraction`, `Ride`, `Show`, `Inspectable`, `Toilet` |
| 3 Waiting line | Strict FIFO; no fixed cap; add, remove next, display in order; log every operation | `Queue<Visitor>` inside `Attraction` |
| 4 History | Duplicates allowed; record, contains, count, display; age order; a second order independent of age | `List<Visitor>`, `NameTicketComparator` |
| 5 Operation | Batch size; cycle counter; three Ride refusal reasons; Show runs to an empty house; queue-to-history movement | `Attraction.runCycle()` template |
| 6 Park | Many attractions; direct lookup by id; seats per attraction; distinct visitors | `Park` with `HashMap` and `HashSet` |
| 7 Persistence | Save attractions, operators, queues and histories; restore; handle missing, unreadable and malformed input; close resources | `ParkStorage`, `AuditTrail` |
| 8 Concurrency | Run attractions at the same time; wait for all; maintain a shared park total; thread safety | `AttractionTask`, `ExecutorService`, `synchronized` |

### 2.2 Terminal Interaction Requirements

Beyond the eight parts, the terminal console provides:

- view attractions, visitors, staff, toilets, one attraction's queue and history, and the audit trail;
- add and remove attractions, visitors, staff and toilets;
- assign an operator;
- queue a visitor;
- run one cycle;
- inspect a Ride or a Toilet;
- print statistics;
- save and load;
- run the eight-part demonstration from the console.

### 2.3 Constraints

- Java standard library only; no third-party library.
- No database; data is stored in files.
- No web layer; all input and output are terminal-based.
- Java comments are in English; source text is ASCII on the original English version.
- The eight-part demo must run independently of the console.

---

## 3. Overall Architecture

### 3.1 Layers

```
+----------------------------------------------------------+
| Terminal interaction layer                               |
| AssignmentTwo (start menu, eight-part demo, report)      |
| ParkConsole (management console)                         |
+----------------------------------------------------------+
| Repository layer                                         |
| Park (indexes, CRUD, constraints, statistics, concurrency)|
+----------------------------------------------------------+
| Domain model layer                                       |
| Person / Visitor / Staff / Inspectable                   |
| Attraction / Ride / Show / Toilet                        |
| NameTicketComparator                                     |
+----------------------------------------------------------+
| Persistence and concurrency helpers                      |
| ParkStorage (CSV snapshot)  AuditTrail (operation log)   |
| AttractionTask (thread-pool task)                        |
+----------------------------------------------------------+
```

### 3.2 Class Diagram

```mermaid
classDiagram
    class Person {
        <<abstract>>
        -String id
        -String name
        -int age
        +getId() String
        +getName() String
        +getAge() int
        +getPersonType() String
        +equals(Object) boolean
        +hashCode() int
    }
    class Visitor {
        -String ticketType
        +compareTo(Visitor) int
    }
    class Staff {
        -String position
        -List~String~ inspectionLog
        +beginInspection(Inspectable) boolean
        +completeInspection(Inspectable, String) void
        +performInspection(Inspectable) boolean
    }
    class Inspectable {
        <<interface>>
        +getInspectionTargetName() String
        +beginInspection(Staff) void
        +recordInspectionResult(String) void
        +endInspection() void
        +isUnderInspection() boolean
        +getLastInspectionResult() String
        +getStatus() String
    }
    class Attraction {
        <<abstract>>
        -String id
        -String name
        -Queue~Visitor~ waitingLine
        -List~Visitor~ visitHistory
        -Staff operator
        -int visitorsPerCycle
        -int cyclesRun
        +runCycle() int
        +canRun() boolean
        +refusalReason() String
        +addVisitor(Visitor) boolean
        +serveNextVisitor() Visitor
        +recordVisit(Visitor) void
    }
    class Ride
    class Show
    class Toilet
    class Park {
        -Map~String,Attraction~ attractionsById
        -List~Attraction~ registrationOrder
        -Map~String,Visitor~ visitorsById
        -Map~String,Staff~ staffById
        -Map~String,Toilet~ toiletsById
        -int totalVisitorsServed
    }
    class ParkStorage
    class AuditTrail
    class AttractionTask
    class ParkConsole
    class AssignmentTwo

    Person <|-- Staff
    Person <|-- Visitor
    Visitor ..|> Comparable
    Attraction <|-- Ride
    Attraction <|-- Show
    Ride ..|> Inspectable
    Toilet ..|> Inspectable
    Staff ..> Inspectable
    Park o-- Attraction
    Park o-- Visitor
    Park o-- Staff
    Park o-- Toilet
    Attraction --> Staff
    Attraction --> Visitor
    Park ..> ParkStorage
    Park ..> AuditTrail
    Park ..> AttractionTask
    AssignmentTwo ..> Park
    AssignmentTwo ..> ParkConsole
    ParkConsole ..> Park
```

### 3.3 Class Groups

| Group | Classes | Responsibility |
|---|---|---|
| People model | `Person`, `Visitor`, `Staff` | Immutable identity; staff and visitor differences |
| Attraction model | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable` | Shared queue/history/cycle machinery and the inspection contract |
| Ordering | `NameTicketComparator` | Name plus ticket type, never age |
| Repository | `Park` | Indexes, CRUD, constraints, statistics and concurrency |
| Persistence | `ParkStorage`, `AuditTrail` | CSV snapshot, tolerant loading and operation log |
| Concurrency | `AttractionTask` | One `Callable` per attraction |
| Terminal interaction | `ParkConsole`, `AssignmentTwo` | Management console, start menu, demo and report |

---

## 4. Core Class Design

### 4.1 `Person`

**Responsibility:** hold the shared identity of every person and validate it at construction time.

**Key decisions:**

- `id`, `name` and `age` are `private final`. There are no setters.
- The id must contain digits only; the name must not be empty, contain a comma or span multiple lines; the age must be between 0 and 120.
- `equals` and `hashCode` use the runtime class and the id. A staff member with id 1001 is not the same person as a visitor with id 1001.
- `toString` provides the shared `id`, `name` and `age` part; subclasses add their role-specific fields.

**Why immutability:** the brief requires external code to read a person but never put it into an invalid state. Immutability removes that risk completely. It also makes person objects safe to share with worker threads and keeps hash-based collections stable.

### 4.2 `Visitor`

**Responsibility:** add a ticket type to the person identity and provide age ordering.

**Key decisions:**

- `ticketType` defaults to `Day Pass`; there are constructors with and without the ticket type.
- `Visitor implements Comparable<Visitor>`: age first, id as a stable tie-breaker.
- The age order is a reporting order, not an identity rule. Two objects with the same id are the same person even if their age differs. No `TreeSet` or `TreeMap` of visitors is used, so this deliberate difference from `equals` cannot corrupt a collection.

### 4.3 `Staff`

**Responsibility:** add a position to the person identity and carry out inspections.

**Key decisions:**

- `position` defaults to `Attendant`.
- `beginInspection(Inspectable)` closes the target; it refuses if the target is already under inspection.
- `completeInspection(Inspectable, String)` records the result and reopens the target. The reopen is in a `finally` block, so a rejected result cannot leave the target closed forever.
- `performInspection(Inspectable)` is a convenience overload with a default result.
- `inspectionLog` records what was checked; its public view is unmodifiable.

**Why inspection lives on staff:** staff perform the check; the target only needs to close, record and reopen itself.

### 4.4 `Inspectable`

**Responsibility:** define the minimal contract shared by everything staff can inspect.

The interface contains only:

- a log-friendly name;
- begin inspection (close);
- record the inspection result;
- end inspection (reopen);
- whether an inspection is in progress;
- the last result;
- the current status (`OPEN` or `CLOSED FOR INSPECTION`).

**Why an interface rather than an attraction base class:** a toilet is not an attraction and shares no ancestor with a ride. Putting inspection into `Attraction` would make it impossible to reuse for a toilet. The interface deliberately excludes queues, histories and cycles, which are attraction-specific.

### 4.5 `Attraction`

**Responsibility:** hold the shared waiting line, visit history, operator, batch size, cycle counter and cycle flow.

**Key fields:**

- `Queue<Visitor> waitingLine`: backed by `LinkedList`, FIFO.
- `List<Visitor> visitHistory`: backed by `ArrayList`, duplicates allowed, service order preserved.
- `Staff operator`: optional association.
- `int visitorsPerCycle`: batch size.
- `int cyclesRun`: number of successful cycles today.
- `Park park`: the owning park, used for the shared counter.

**Key methods:**

- `addVisitor`, `serveNextVisitor`, `removeVisitorFromLine`, `displayWaitingLine`;
- `recordVisit`, `hasVisited`, `getHistorySnapshot`;
- `displayHistory`, `displayHistoryByAge`, `displayHistoryByNameThenTicket`;
- `assignOperator`, `removeOperator`;
- `runCycle` (final template), `canRun` and `refusalReason` (abstract), `serveBatch` (private);
- `toSignature`, used to compare a saved park with a restored one.

**Why an abstract class:** attractions share a large amount of state and behaviour, and the brief forbids creating a generic attraction. An abstract class expresses both facts.

### 4.6 `Ride`

**Responsibility:** a ride, which is inspectable and has strict run rules.

**Rules:** a ride may run only when it has an operator, at least one visitor waiting and no inspection in progress. The refusal reasons are reported in priority order: no operator, closed for inspection, no visitors.

**Inspection state:** `underInspection` and `lastInspectionResult` belong to `Ride`. `beginInspection` closes the ride; `endInspection` reopens it; `canRun` checks the flag.

### 4.7 `Show`

**Responsibility:** a show, which is not inspectable and runs even to an empty house.

**Rules:** a show runs whenever it has an operator. With an empty queue it serves zero visitors but still counts as a cycle. Without an operator it refuses.

**Why an empty show still counts:** the brief states that a performance goes ahead even to an empty house.

### 4.8 `Toilet`

**Responsibility:** a park facility that is not an attraction but can still be inspected.

**Design:** it does not extend `Attraction`; it only implements `Inspectable`. It has an id, a location, an inspection flag and the last result. This is the main evidence that the inspection contract serves otherwise unrelated types.

### 4.9 `Park`

**Responsibility:** the in-memory repository and the core of the database-like behaviour.

**Indexes:**

- `Map<String, Attraction> attractionsById`
- `List<Attraction> registrationOrder` for deterministic reports
- `Map<String, Visitor> visitorsById`
- `Map<String, Staff> staffById`
- `Map<String, Toilet> toiletsById`
- `List<Toilet> toiletOrder`
- `AuditTrail audit`
- `int totalVisitorsServed`, protected by synchronized methods

**CRUD and constraints:**

- add/remove attractions, visitors, staff and toilets;
- reject duplicate ids;
- a visitor in a history cannot be deleted;
- a staff member still operating an attraction cannot be deleted;
- deleting an unreferenced visitor removes the person from every waiting line first.

**Queries:** lookup by id, seats per attraction, total seats, distinct visitors and `signature`.

**Concurrency entry point:** `runAllConcurrently(int rounds)`.

### 4.10 `ParkStorage`

**Responsibility:** save the park as a CSV snapshot and restore it.

**Key decisions:**

- One file with typed records: `STAFF`, `VISITOR`, `TOILET`, `ATTRACTION`, `QUEUE` and `HISTORY`.
- People are collected and de-duplicated by id before writing.
- Loading groups records by type and then processes them in dependency order, so a hand-edited file does not depend on line order.
- Each record has its own `try/catch`; a bad line is reported with its line number and skipped while the rest loads.
- Every stream uses `try-with-resources`.
- After loading, the shared counter is rebuilt from the histories.

### 4.11 `AuditTrail`

**Responsibility:** an append-only operation log, similar to a database transaction log.

**Format:** `timestamp|action|entity|id|details`.

**Design:**

- one line per operation, appended;
- pipes and newlines inside fields are cleaned;
- if the file cannot be written, the trail is disabled after one message but the main program continues;
- reading returns all entries; reports display only the most recent ones.

### 4.12 `AttractionTask`

**Responsibility:** run one attraction's cycles on a worker thread and return the number of visitors it served.

**Design:** it implements `Callable<Integer>`, calls `runCycle()` for the requested number of rounds, sums the returned values and prints the thread name and start/finish messages. The returned subtotal is used for cross-checking the park counter.

### 4.13 `ParkConsole`

**Responsibility:** the terminal management interface.

**Design principles:**

- it only prompts and prints; it contains no business rules;
- every operation is delegated to `Park`;
- the menu is grouped into view, attractions, visitors, staff, operations, facilities and records/persistence;
- invalid input, illegal arguments and cancelled operations do not crash the program;
- exit asks whether to save.

### 4.14 `AssignmentTwo`

**Responsibility:** program entry, start menu, eight-part demonstration and saved-park report.

**Design principles:**

- `main` only dispatches modes;
- `runDemonstration()` calls `demoPart1()` through `demoPart8()`;
- each demo uses `check(...)` assertions and prints a final pass/fail count;
- after the demo a showcase park is saved for `report` and `manage`;
- all output is terminal text with no web dependency.

---

## 5. The Eight Parts in Detail

### Part 1 - People

**Implementation:** `Person`, `Visitor`, `Staff`.

**Terminal demonstration:**

1. Print two staff members, one with an explicit position and one with the default position.
2. Print four visitors, one with the default ticket type.
3. Copy the visitors to an `ArrayList` and sort them with `Collections.sort` by age.
4. Create a visitor with the same id and show `equals` and matching hash codes.
5. Create a visitor with the same name but a different id and show that it is not equal.
6. Try an invalid id, an empty name and age 200; catch and print the validation messages.

**Pitfall:** do not add an id setter; do not use name and age for equality; `compareTo` must handle equal ages.

### Part 2 - Attractions and Inspection

**Implementation:** `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `Staff`.

**Terminal demonstration:**

1. Create a Ride, a Show and a Toilet.
2. Assign an operator to the Ride, remove the operator and assign again.
3. Queue two visitors; start an inspection: the status becomes `CLOSED FOR INSPECTION` and `canRun` is false.
4. Call `runCycle()` during the inspection: it is refused with a reason.
5. Complete the inspection: the status returns to `OPEN` and the ride can run.
6. Have the same staff member inspect the Toilet, proving that one `Inspectable` parameter accepts different implementations.
7. Show `ride instanceof Inspectable` is true. A Show does not implement the interface, so `performInspection(show)` does not compile.

**Pitfall:** do not put inspection methods in `Attraction`; do not make `Show` inspectable; the closed state must actually block a cycle, not merely print a message.

### Part 3 - The Waiting Line

**Implementation:** `Attraction.waitingLine`, a `Queue` backed by `LinkedList`.

**Terminal demonstration:**

1. Add four visitors in order.
2. Try to add the same visitor again: rejected as already waiting.
3. Display the line: the order matches arrival order.
4. Remove the next visitor: the first arrival is returned.
5. Display the line again: the front has moved.
6. Try to remove from an empty line: null is returned and a message is printed.

**Pitfall:** do not simulate a queue with `ArrayList.remove(0)`; do not use `PriorityQueue`, which orders by priority rather than arrival; do not allow one person to hold two places.

### Part 4 - Visit History

**Implementation:** `Attraction.visitHistory`, a `List` backed by `ArrayList`; `NameTicketComparator`.

**Terminal demonstration:**

1. Record four visits, including the same visitor twice and two visitors with the same name but different ticket types.
2. Print the history size.
3. Check whether a visitor appears; check an unknown visitor.
4. Display the history in service order.
5. Display it by age.
6. Display it by name, then ticket type.
7. Assert that the first stored history entry is still first after the sorted displays.

**Pitfall:** copy the list before sorting; the second order must not use age; `contains` depends on `equals`, so equality must use the id.

### Part 5 - Operating an Attraction

**Implementation:** `Attraction.runCycle()` and `serveBatch()`.

**Terminal demonstration:**

1. A Ride with batch size 2 and five visitors.
2. Run three cycles: 2, 2 and 1 visitors; `cycles=3`, `history=5`.
3. A fourth attempt is refused because the queue is empty.
4. Remove the operator and try again: refused because there is no operator.
5. Reassign, start an inspection and try again: refused because the ride is closed.
6. Complete the inspection and run again: success.
7. Run an empty Show: success, `cycles+1`, history unchanged.
8. Run a Show without an operator: refused.

**Pitfall:** all three Ride refusal reasons must be reachable; an empty Show still counts as a cycle; `cyclesRun` increments only on a successful cycle.

### Part 6 - Managing the Park

**Implementation:** `Park` with `HashMap` and `HashSet`.

**Terminal demonstration:**

1. Register three attractions; try a duplicate id and show the rejection.
2. Add visitors and staff; assign an operator.
3. Queue and run cycles to create histories.
4. Look up an attraction by id; look up a missing id.
5. Print seats per attraction, total seats and distinct visitors.
6. Delete an unreferenced visitor: success.
7. Delete a visitor in a history: refused because the history is permanent.
8. Delete an operator still attached to an attraction: refused.
9. Remove the operator, then delete the staff member: success.

**Pitfall:** seats and distinct visitors are different measures; duplicate ids must be rejected; the delete constraints are the main database-like evidence.

### Part 7 - Backup and Restore

**Implementation:** `ParkStorage` and `AuditTrail`.

**Terminal demonstration:**

1. Build a park with two attractions, two operators, queues and histories.
2. Save it to `data/park-data.txt`.
3. Load it into a fresh park.
4. Compare `signature()`: true.
5. Load a missing file: empty park with a message.
6. Load a damaged file: the bad line is skipped and the good records still load.
7. Load a directory path: reported as not a file and returns an empty park.
8. Print the restore summary.

**Pitfall:** loading must not throw to `main`; a bad line must not lose the rest of the park; every stream must close; the restored counter must match the histories.

### Part 8 - Concurrency

**Implementation:** `ExecutorService`, `AttractionTask`, `synchronized`.

**Terminal demonstration:**

1. Build two Rides and one Show with enough visitors for four cycles.
2. Record seats and cycles before the run.
3. Call `runAllConcurrently(4)`: the pool runs the attractions at the same time.
4. `invokeAll` waits for all tasks.
5. Print seats, cycles and the park-wide counter after the run.
6. Assert that every attraction ran four cycles, the counter equals the new seats and the histories grew by the same amount.

**Pitfall:** do not start raw threads and leave them unjoined; do not update a shared `int` with `++`; shut down the executor; each attraction must be owned by one worker so its queue and history are not mutated concurrently.

---

## 6. Collections and Ordering

### 6.1 Collection Choices

| Collection | Use | Complexity | Why not another structure |
|---|---|---|---|
| `LinkedList` as `Queue<Visitor>` | Waiting line | `offer/poll` O(1) | `ArrayList` shifts all elements on front removal; `PriorityQueue` is not FIFO |
| `ArrayList<Visitor>` | Visit history | Append amortized O(1); iteration O(n) | `HashSet` loses duplicates and order; `LinkedList` has slower random access |
| `ArrayList<Attraction>` | Registration order | `add` O(1) | `HashMap` iteration order is not stable for reports |
| `HashMap<String, Attraction>` | Lookup by id | `get/put` average O(1) | `ArrayList` lookup is O(n); `TreeMap` is O(log n) and unnecessary |
| `HashSet<Visitor>` | Distinct visitors | `add` average O(1) | `ArrayList.contains` is O(n); `TreeSet` needs ordering |
| `ArrayList<String>` | Audit and inspection logs | Append O(1) | No key lookup is needed |

### 6.2 Two Orderings

- **Age:** `Visitor implements Comparable<Visitor>`; `Collections.sort` on a copied history.
- **Name and ticket:** `NameTicketComparator`, case-insensitive name first and ticket type second. It never reads age.
- Sorted display uses a copy of `visitHistory`; the real history keeps service order.
- `Collections.sort` is stable, so identical name/ticket pairs keep their original service order without an extra tie-breaker.

### 6.3 Equality

- `Person.equals` uses the runtime class and the id.
- `HashSet<Visitor>` de-duplication, `Queue.contains` and `List.contains` all depend on it.
- Name, age and ticket type do not participate: one person can change ticket type, and names can repeat.

---

## 7. Template Method, Polymorphism and Interfaces

### 7.1 Template Method

`Attraction.runCycle()` is `final`:

1. call `canRun()`;
2. if false, print `refusalReason()` and return 0;
3. otherwise call `serveBatch()`: take a batch from the front, add it to the history, increment `cyclesRun`, print a message and update the park total.

`Ride` and `Show` implement only `canRun()` and `refusalReason()`; they do not copy the serving flow.

**Value:** the flow is written once, subclasses only supply rules, and a new attraction type cannot accidentally break the queue/history sequence.

### 7.2 Polymorphism

- `Staff.performInspection(Inspectable)` accepts a `Ride` or a `Toilet`; the correct implementation runs at runtime.
- `Park.getAttractions()` holds `Attraction` references that may be `Ride` or `Show`; `runCycle()` dispatches dynamically.
- `Park.inspectRide` checks `instanceof Ride` before casting, so only a real ride is inspected.

### 7.3 Interfaces

`Inspectable` contains only inspection operations. `Toilet` and `Ride` share no ancestor but can be inspected by the same staff method. This is the direct evidence for the brief's requirement of a reusable contract for otherwise unrelated types.

---

## 8. Persistence Design

### 8.1 File Format

File: `data/park-data.txt`, with a version marker:

```
#PROG2004 A2 PARK DATA v1
```

Record types:

| Type | Format | Meaning |
|---|---|---|
| `STAFF` | `STAFF,id,name,age,position` | Staff member |
| `VISITOR` | `VISITOR,id,name,age,ticketType` | Visitor |
| `TOILET` | `TOILET,id,location` | Facility |
| `ATTRACTION` | `ATTRACTION,RIDE\|SHOW,id,name,perCycle,cycles,operatorId` | Attraction; operator may be empty |
| `QUEUE` | `QUEUE,attractionId,visitorId,...` | Waiting line in order |
| `HISTORY` | `HISTORY,attractionId,visitorId,...` | Visit history; duplicates allowed |

Example:

```
#PROG2004 A2 PARK DATA v1
STAFF,1001,Alice Brown,34,Senior Ride Operator
VISITOR,2001,Ben Carter,12,Day Pass
TOILET,T301,Main Plaza
ATTRACTION,RIDE,R101,Thunder Run,3,2,1001
HISTORY,R101,2001,2002,2003
QUEUE,R102,2008
```

### 8.2 Save Flow

1. Collect staff, visitors, toilets and attractions from the park.
2. De-duplicate staff and visitors by id and write them sorted.
3. Write attractions; leave the operator field empty when there is no operator.
4. Write non-empty queues and histories.
5. Use `PrintWriter` + `BufferedWriter` + `FileWriter` inside `try-with-resources`.
6. Check `checkError()` and report the path and reason on failure.

### 8.3 Load Flow

1. Check that the file exists and is a regular file; return an empty park for a missing file or a directory.
2. Read line by line with `BufferedReader` inside `try-with-resources`.
3. Skip blank lines and `#` comments; group records by type.
4. Process `STAFF`, `VISITOR` and `TOILET` first, then `ATTRACTION`, then `QUEUE` and `HISTORY`.
5. Validate field counts, number formats, duplicate ids and references.
6. Skip a bad line with its line number; keep the good records.
7. Rebuild the park counter from the restored histories and print a summary.

### 8.4 Failure Matrix

| Situation | Behaviour |
|---|---|
| File does not exist | Message; return an empty park |
| Path is a directory | "is not a file"; return an empty park |
| Cannot read | Catch `IOException`; return an empty park |
| Bad number | Skip the line and name the field |
| Wrong field count | Skip the line and print expected/actual counts |
| Unknown record type | Skip and warn |
| Unknown attraction reference | Skip that queue/history record |
| Unknown visitor reference | Skip that id, keep the others |
| Duplicate person id | Keep the first and warn |
| Duplicate attraction id | Skip the second |
| Duplicate toilet id | Keep the first and warn |

---

## 9. Concurrency Design

### 9.1 Thread Model

- The main thread creates the park, registers attractions and calls `runAllConcurrently(rounds)`.
- `Executors.newFixedThreadPool(min(attractions, 4))` creates the pool.
- Each attraction is one `AttractionTask implements Callable<Integer>`.
- `invokeAll(tasks)` blocks until every task completes.
- `finally` calls `shutdown()` and `awaitTermination(30, TimeUnit.SECONDS)`.
- Each attraction's queue, history and cycle counter are accessed by one worker, so they need no extra lock.
- The only shared state is `Park.totalVisitorsServed`, protected by synchronized methods.

### 9.2 Why `int++` Is Unsafe

`totalVisitorsServed += served` is a read-modify-write sequence. Two threads can read the same old value and the later write can overwrite the earlier one, losing an update. `synchronized` makes the three steps one atomic critical section.

### 9.3 Three-Way Verification

| Measure | Source | Expected |
|---|---|---|
| Sum of task results | `Future<Integer>.get()` | S1 |
| Park counter | `park.getTotalVisitorsServed()` | S2 |
| History increase | seats after - seats before | S3 |

The assertion `S1 == S2 == S3` catches an unfinished task, a lost counter update or a missing history entry.

---

## 10. Database-like Capabilities

| Database idea | Implementation |
|---|---|
| Table / entity | `Staff`, `Visitor`, `Attraction`, `Toilet` |
| Primary key | Numeric person id, attraction code, toilet code |
| Index | `HashMap` fields in `Park` |
| Unique constraint | duplicate ids rejected on insert |
| Foreign key / integrity | a visitor in a history cannot be deleted; an operating staff member cannot be deleted |
| Transaction log | append-only `AuditTrail` |
| Snapshot / backup | `data/park-data.txt` |
| Query | lookup by id, seats, distinct visitors, reports |
| Recovery | tolerant loader that skips bad lines |
| Update | assign operator, queue, run cycle, inspect |

No JDBC, SQL, SQLite or other database is used. Data lives in memory and is persisted as text.

---

## 11. Terminal Interaction Design

### 11.1 Start Menu

```
============================================================
THEME PARK MANAGEMENT
============================================================
 1. Open the management console
 2. Run the eight-part assessment demonstration
 3. View the saved park report
 0. Exit
```

### 11.2 Management Console Menu

| Group | Options |
|---|---|
| View records | attractions, visitors, staff, toilets, one attraction's queue/history, audit trail |
| Attractions | add Ride, add Show, remove attraction |
| Visitors | add visitor, remove visitor |
| Staff | add staff, remove staff, assign operator |
| Operations | queue visitor, run one cycle, inspect Ride, inspect Toilet |
| Facilities | add toilet, remove toilet |
| Records and persistence | statistics report, save, load, run the eight-part demo |

### 11.3 Output Prefixes

| Prefix | Meaning |
|---|---|
| `PARK  \|` | Park-level operation |
| `STAFF \|` | Staff or operator |
| `LINE  \|` | Waiting line |
| `HIST  \|` | Visit history |
| `CYCLE \|` | Cycle run |
| `INSP  \|` | Inspection |
| `SAVE  \|` | Save |
| `LOAD  \|` | Load |
| `CONC  \|` | Concurrency |
| `CONSOLE \|` | Console prompt |

The consistent prefixes let a marker reconstruct the system behaviour from the terminal output.

### 11.4 Typical Console Session

1. Start `java -cp out AssignmentTwo`.
2. Choose `1` for the management console.
3. Choose `7` to add a Ride: id `R900`, name `Test Ride`, batch size `2`.
4. Choose `12` to add staff: id `9001`, name `Test Staff`, age `30`, position `Operator`.
5. Choose `14` to assign `9001` to `R900`.
6. Choose `10` to add visitor `9101`, name `Test User`, age `20`, blank ticket for the default.
7. Choose `15` to queue `9101` for `R900`.
8. Choose `16` to run one cycle for `R900`; one visitor is served.
9. Choose `5` to view `R900`'s queue and history.
10. Choose `22` to save, then `0` to exit and confirm the save.

---

## 12. Code Style and English Comments

- All Java comments are in English; the English source stays ASCII.
- Every class has a class-level Javadoc block explaining its responsibility and design reason.
- Public and protected methods document `@param`, `@return` and `@throws` where relevant.
- Inline comments explain "why", not "what".
- Naming: `PascalCase` for classes, `camelCase` for methods and variables, `UPPER_SNAKE_CASE` for constants.
- Fields are `private final` where possible.
- Invalid constructor arguments throw `IllegalArgumentException`; invalid state throws `IllegalStateException`; I/O failures are caught and logged.
- The Java side avoids untaught features: no streams, lambdas, records, `var`, NIO, JDBC, `AtomicInteger` or third-party libraries.

---

## 13. Testing and Verification

### 13.1 Automated Assertions

The eight-part demonstration contains **39 assertions** covering:

- people ordering, equality and invalid values;
- inspection closing/reopening a ride; Show not inspectable;
- FIFO queue, duplicate rejection and empty queue;
- history duplicates, lookup, three displays and order preservation;
- Ride batching, three refusals and empty Show;
- duplicate registration, lookup, seats/distinct and delete constraints;
- save/restore signature, bad line, missing file and directory path;
- concurrency cycles, counter and history growth.

The terminal ends with:

```
DEMONSTRATION COMPLETE: 39 passed, 0 failed
```

### 13.2 Manual Verification

| Action | Expected |
|---|---|
| Add a duplicate attraction id | Rejected with a message |
| Delete a visitor in a history | Rejected; history is permanent |
| Delete an operating staff member | Rejected until reassigned |
| Run a Ride during inspection | Refused as closed |
| Run an empty Show | Success; cycle count increases |
| Save then load | Attractions, operators, queues and histories match |
| Load a damaged file | Bad line skipped; other data loads |
| Run concurrently | Park total equals the history increase |

---

## 14. Trade-offs and Boundaries

| Decision | Choice | Reason |
|---|---|---|
| Database | No database | The brief does not require one; a file snapshot plus an in-memory repository is sufficient |
| Web | No web layer | The final requirement is terminal-only; fewer dependencies and no compliance risk |
| One file or one file per attraction | One file | Consistent snapshot, people stored once, simpler restore |
| Mutable or immutable people | Immutable | Prevents invalid state, supports thread safety and stable equality |
| History duplicates | Allowed | A visitor may visit several times; seats must count every visit |
| Second order by age | No | The brief requires an order independent of age; name plus ticket is used |
| Logging switch | None | Terminal output is the only verification window |
| `AtomicInteger` | Not used | `synchronized` is enough for Module 6 and stays inside the taught scope |
| Streams or lambdas | Not used | Traditional Java syntax matches the unit scope |

**Known boundaries:**

- The system models one day; it does not handle dates, bookings, payments or real authentication.
- Inspection state is transient and is not written to the snapshot; a restored object starts as open.
- The audit trail keeps appending and has no automatic rotation; the volume is reasonable for a single day.
- The park-wide counter is cumulative. Removing an attraction that has already served visitors does not subtract its old visits from the counter, so a report produced after such a deletion can show a total higher than the current seat count. The eight-part demonstration does not exercise this path.
- The terminal menu is text-based, not a graphical interface.

---

## 15. Build, Run and Submission

### 15.1 Build and Run

```bat
javac -encoding UTF-8 -d out src\*.java
java -cp out AssignmentTwo
```

### 15.2 Directory Structure

```
A2-TongqiZhang 25259696/
├── src/                 15 Java files
├── data/                park-data.txt, audit.log
├── docs/                brief, this document, archive
├── out/                 compiled classes (not for submission)
├── README.md
└── .gitignore
```

### 15.3 Pre-submission Checks

- `javac -Xlint:all` produces no errors or warnings.
- `java -cp out AssignmentTwo demo` prints 39 passed, 0 failed.
- The console can add, remove, queue, run, inspect, save and load.
- `report` prints the saved park.
- Java comments are English and the source is consistent.
- A clean extraction compiles and runs without path dependencies.

---

## Appendix: Class List

| Class / interface | Type | Responsibility |
|---|---|---|
| `AssignmentTwo` | Class | Entry point, start menu, eight-part demo, saved report |
| `Person` | Abstract class | Shared identity and validation |
| `Visitor` | Class | Visitor, ordered by age |
| `Staff` | Class | Staff member, performs inspections |
| `Inspectable` | Interface | Contract for anything staff can inspect |
| `Attraction` | Abstract class | Shared queue, history and cycle template |
| `Ride` | Class | Ride, inspectable |
| `Show` | Class | Show, runs to an empty house |
| `Toilet` | Class | Inspectable facility, not an attraction |
| `NameTicketComparator` | Class | Name plus ticket ordering |
| `Park` | Class | In-memory repository, CRUD, constraints, statistics, concurrency |
| `ParkStorage` | Class | CSV snapshot save/load |
| `AuditTrail` | Class | Append-only operation log |
| `AttractionTask` | Class | Thread-pool task |
| `ParkConsole` | Class | Terminal management console |
