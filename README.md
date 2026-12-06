# PROG2004 Assessment 2 - Theme Park Management

A Java implementation of the theme park attraction and visitor management
backbone, extended with a terminal management console, a file-based repository
and an append-only audit trail. Every part of the program is presented in the
terminal; there is no web page and no external presentation layer.

## Features

- **Eight-part demonstration** required by the assessment brief, run from
  `AssignmentTwo` with clear console evidence and 39 self-checks.
- **OOP model**: immutable `Person`/`Visitor`/`Staff`, abstract `Attraction`,
  `Ride`/`Show`, reusable `Inspectable` contract, and `Toilet` as a
  non-attraction that can still be inspected.
- **Collections**: FIFO waiting line, append-only visit history, O(1) park
  lookup, and a distinct-visitor set.
- **Management console**: add and remove attractions, visitors, staff and
  toilets; assign operators; queue visitors; run cycles; inspect rides and
  toilets; view records; save and load.
- **File-based repository**: a typed CSV snapshot, tolerant loading, referential
  integrity checks and an append-only audit trail. No database and no external
  library.
- **Concurrency**: attractions run on a fixed thread pool; `invokeAll` waits for
  every task; a `synchronized` park-wide counter is verified against two
  independent totals.
- **Terminal report**: `java AssignmentTwo report` prints the saved park as a
  compact terminal report.

## Documentation

- [A2 设计思路](docs/A2-设计思路.md) - full Chinese design document covering
  architecture, classes, the eight parts, collections, persistence, concurrency
  and terminal interaction.
- [A2 Design Ideas (English)](docs/A2-Design-Ideas.md) - the English counterpart
  of the design document.
- [Assessment brief](<docs/PROG2004-T5-2026 A2 Assessment Brief.pdf>) - the
  unit's official brief.

## Project layout

```
A2-TongqiZhang 25259696/
├── src/                      Java source (15 files)
│   ├── AssignmentTwo.java    entry point, start menu, eight-part demo, report
│   ├── Person.java           abstract immutable identity
│   ├── Visitor.java          visitor, ordered by age
│   ├── Staff.java            staff, inspection operations
│   ├── Inspectable.java      inspection contract
│   ├── Attraction.java       shared queue, history, cycle template
│   ├── Ride.java             ride rule and inspectable state
│   ├── Show.java             show rule (runs to an empty house)
│   ├── Toilet.java           inspectable facility, not an attraction
│   ├── NameTicketComparator.java  name + ticket ordering, never age
│   ├── Park.java             repository, CRUD, indexes, totals, concurrency
│   ├── ParkStorage.java      tolerant CSV save/load
│   ├── AuditTrail.java       append-only operation log
│   ├── AttractionTask.java   one attraction's work on a thread pool
│   └── ParkConsole.java      interactive terminal console
├── data/
│   ├── park-data.txt         generated snapshot
│   └── audit.log             generated audit trail
├── docs/                     assessment brief and Chinese design document
└── out/                      compiled classes (not for submission)
```

## Build and run

JDK 8 or newer is sufficient; the project was compiled with JDK 26.

```bat
javac -encoding UTF-8 -d out src\*.java
java -cp out AssignmentTwo
```

The default command opens a small terminal menu:

1. Open the management console
2. Run the eight-part assessment demonstration
3. View the saved park report
0. Exit

Direct modes are also available:

```bat
java -cp out AssignmentTwo demo
java -cp out AssignmentTwo manage
java -cp out AssignmentTwo report
```

`demo` runs the eight parts and saves a showcase park. `manage` opens the
console with the saved park (or the showcase park if no snapshot exists).
`report` prints the saved park, its attractions, visitors, staff and the last
ten audit entries.

## Using the management console

The console is grouped by task:

- **View records**: attractions, visitors, staff, toilets, one attraction's
  queue and history, audit trail.
- **Attractions**: add a ride, add a show, remove an attraction.
- **Visitors**: add or remove a visitor.
- **Staff**: add or remove a member of staff, assign an operator.
- **Operations**: queue a visitor, run one cycle, inspect a ride or a toilet.
- **Facilities**: add or remove a toilet.
- **Records and persistence**: reports, save park, load park, run the eight-part
  demonstration.

Every operation goes through `Park`, so the console contains no duplicated
business rules. Errors such as a duplicate id, a missing reference or an attempt
to delete a visitor who appears in a history are reported and do not crash the
program.

## Database-like design without a database

| Database idea | Implementation |
|---|---|
| Table / entity | `Staff`, `Visitor`, `Attraction`, `Toilet` |
| Primary key | Numeric person id, attraction code, toilet code |
| Index | `HashMap` fields in `Park` |
| Unique constraint | duplicate ids rejected on insert |
| Foreign key / integrity | a visitor in a history cannot be deleted; a staff member still operating an attraction cannot be deleted |
| Transaction log | append-only `AuditTrail` in `data/audit.log` |
| Snapshot / backup | typed CSV in `data/park-data.txt` |
| Query | lookup by id, seats per attraction, distinct visitors, reports |
| Recovery | tolerant loader skips a bad line and keeps the rest |

The snapshot is a single file, which keeps the attractions, their operators and
the visitor references consistent. A separate file per attraction was rejected
because shared people would be duplicated and cross-file consistency would be
harder to guarantee.

## The eight-part demonstration

| Part | Evidence in the demonstration |
|---|---|
| 1 - People | immutable identity, overloaded constructors, `toString`, `equals`/`hashCode` by id, `Comparable` by age, invalid input rejected |
| 2 - Attractions | abstract `Attraction`, template `runCycle`, `Ride` and `Show` rules, `Inspectable` used by `Ride` and `Toilet`, ride closed during inspection |
| 3 - Waiting line | `Queue`/`LinkedList`, FIFO behaviour, duplicate visitor rejected, empty-line feedback |
| 4 - Visit history | `List`/`ArrayList` allowing repeats, lookup by visitor identity, display by age and by name + ticket (no age) |
| 5 - Operating | batch size, cycle counter, three ride refusal reasons, empty-house show, queue-to-history movement |
| 6 - Managing | `HashMap` lookup, duplicate id rejected, seats versus distinct visitors, delete constraints |
| 7 - Backup | save, restore, signature comparison, missing file, damaged line, directory path |
| 8 - Concurrency | fixed thread pool, `invokeAll`, `synchronized` total, three-way reconciliation |

## Collections and why

| Collection | Used for | Reason |
|---|---|---|
| `Queue<Visitor>` backed by `LinkedList` | waiting line | FIFO, O(1) offer/poll, unbounded |
| `ArrayList<Visitor>` | visit history | repeats allowed, service order preserved, O(1) append |
| `HashMap<String, Attraction>` | park lookup | O(1) get/put by id |
| `ArrayList<Attraction>` | registration order | deterministic reports |
| `HashSet<Visitor>` | distinct visitors | uniqueness via `equals`/`hashCode` |
| `ArrayList<String>` | audit entries and inspection log | append-only lists |

## Design decisions

- **Immutability first**: person objects are validated in the constructor and
  have no setters. An object that exists is always valid, and the objects are
  safe to share with worker threads.
- **Template method**: `Attraction.runCycle()` is final and contains the shared
  sequence. `Ride` and `Show` supply only `canRun()` and `refusalReason()`.
- **Interface over inheritance**: `Toilet` and `Ride` share no ancestor, so the
  inspection contract is an interface, not a base class.
- **Two orderings, two mechanisms**: `Comparable` orders by age; a separate
  `Comparator` orders by name and ticket type. The comparator never reads age.
- **Copy before sorting**: sorted history views use a copy, so the real history
  keeps service order.
- **Tolerant persistence**: a bad line is reported with its line number and
  skipped; the rest of the park still loads. Every stream uses
  `try-with-resources`.
- **Synchronized total**: each attraction updates the shared park total as it
  serves visitors; `synchronized` makes the read-modify-write atomic.
- **Terminal only**: all prompts and reports are printed by `AssignmentTwo` and
  `ParkConsole`; the program has no dependency on a browser, a server or a
  build tool.

## Sample output

```
============================================================
PART 8 - RUNNING THE PARK CONCURRENTLY
============================================================
...
CONC  | all tasks finished; tasks served 20, park-wide total 20
...
[PASS] every attraction ran four cycles
[PASS] park counter matches the served total
[PASS] histories grew by the served total

============================================================
DEMONSTRATION COMPLETE: 39 passed, 0 failed
============================================================
```

## Terminal report

`java -cp out AssignmentTwo report` prints a read-only summary:

```
============================================================
SAVED PARK REPORT
============================================================
Attractions: 3 | Visitors: 8 | Staff: 3 | Toilets: 1
Seats served: 9 | Distinct visitors: 7 | Park-wide counter: 9

--- attractions -------------------------------------------
R101 | Ride | Thunder Run | operator=1001 | waiting=0 | served=5 | cycles=2
S201 | Show | Starlight Circus | operator=1002 | waiting=0 | served=2 | cycles=2
R102 | Ride | River Rapids | operator=1001 | waiting=1 | served=2 | cycles=1
...
```

## Academic integrity note

This repository is a **reference exemplar** for teaching and comparison. The
assessment brief classifies GenAI use at Level 2 and does not permit GenAI to
write the submitted code or comments, or to create the explanation video. If
this implementation is submitted as a student's own work, check the unit's
GenAI rules and declare any use honestly; be prepared to explain every line in
an interview.

## Troubleshooting

- **`javac` is not recognised**: install a JDK and add its `bin` directory to
  `PATH`.
- **No saved park**: run `java -cp out AssignmentTwo demo` first; `report` and
  `manage` need `data/park-data.txt`.
- **A save cannot be written**: check that the project folder is writable; the
  program reports the failing path and keeps running.
- **A console input error**: the console reports the message and returns to the
  menu rather than terminating the program.
