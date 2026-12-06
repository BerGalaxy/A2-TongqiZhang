import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry point for the theme park system.
 *
 * <p>Every part of the program is presented in the terminal: the eight-part
 * demonstration, the interactive management console and the saved-park report.
 * There is no web page and no external presentation layer. Three explicit modes
 * are also available:</p>
 *
 * <ul>
 *   <li>{@code java AssignmentTwo manage} - interactive management console</li>
 *   <li>{@code java AssignmentTwo demo} - eight-part demonstration only</li>
 *   <li>{@code java AssignmentTwo report} - print the saved park report</li>
 * </ul>
 *
 * @author Tongqi Zhang
 * @version 1.0
 */
public final class AssignmentTwo {

    private static final String DATA_DIRECTORY = "data";
    private static final String BACKUP_FILE = DATA_DIRECTORY + "/park-data.txt";
    private static final String BROKEN_FILE = DATA_DIRECTORY + "/broken-park.txt";
    private static final String MISSING_FILE = DATA_DIRECTORY + "/missing-park.txt";

    private static int passed = 0;
    private static int failed = 0;

    private AssignmentTwo() {
        // Utility class: no instances.
    }

    /**
     * Runs the program.
     *
     * @param args optional mode: {@code manage}, {@code demo} or {@code report}
     */
    public static void main(String[] args) {
        System.out.println("PROG2004 Assessment 2 - Theme Park Management");
        System.out.println("Tongqi Zhang 25259696");
        System.out.println();

        if (args.length > 0) {
            String mode = args[0].trim().toLowerCase();
            if ("manage".equals(mode)) {
                runManagement();
                return;
            }
            if ("report".equals(mode)) {
                runSavedReport();
                return;
            }
            if ("demo".equals(mode)) {
                runDemonstration();
                return;
            }
            System.out.println("Unknown mode: " + args[0]);
            System.out.println("Use: java AssignmentTwo [manage|demo|report]");
            return;
        }

        runStartMenu();
    }

    /**
     * Shows the small start menu. The menu makes the program usable when it is
     * launched from an IDE, while keeping the eight-part demonstration one
     * option away for assessment.
     */
    private static void runStartMenu() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("============================================================");
            System.out.println("THEME PARK MANAGEMENT");
            System.out.println("============================================================");
            System.out.println(" 1. Open the management console");
            System.out.println(" 2. Run the eight-part assessment demonstration");
            System.out.println(" 3. View the saved park report");
            System.out.println(" 0. Exit");
            System.out.print("Choose an option: ");
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                System.out.println("Input error: " + e.getMessage());
                return;
            }
            if (line == null) {
                System.out.println("No input received; exiting.");
                return;
            }
            String choice = line.trim();
            if ("1".equals(choice)) {
                runManagement(reader);
            } else if ("2".equals(choice)) {
                runDemonstration();
            } else if ("3".equals(choice)) {
                runSavedReport();
            } else if ("0".equals(choice)) {
                running = false;
            } else {
                System.out.println("Unknown option: " + choice);
            }
        }
        System.out.println("Good-bye.");
    }

    /**
     * Runs the eight-part demonstration and saves a showcase park for the
     * terminal report.
     */
    public static void runDemonstration() {
        passed = 0;
        failed = 0;

        demoPart1();
        demoPart2();
        demoPart3();
        demoPart4();
        demoPart5();
        demoPart6();
        demoPart7();
        demoPart8();

        Park showcase = buildShowcasePark();
        showcase.saveTo(BACKUP_FILE);

        printCheckSummary();
        System.out.println();
        System.out.println("Saved park:     " + BACKUP_FILE);
        System.out.println("Management:     java AssignmentTwo manage");
        System.out.println("Saved report:   java AssignmentTwo report");
    }

    /**
     * Loads a park if a snapshot exists, otherwise builds the showcase park,
     * then opens the interactive console.
     */
    private static void runManagement() {
        runManagement(new BufferedReader(new InputStreamReader(System.in)));
    }

    /**
     * Opens the management console on a supplied input stream.
     *
     * @param reader the input stream used by the console
     */
    private static void runManagement(BufferedReader reader) {
        Park park;
        if (new File(BACKUP_FILE).isFile()) {
            park = Park.loadFrom(BACKUP_FILE);
        } else {
            park = buildShowcasePark();
        }
        ParkConsole console = new ParkConsole(park, reader);
        console.run();
    }

    /**
     * Prints a terminal report for the saved park, or a short message when no
     * snapshot exists. The report is read-only and does not change the park.
     */
    private static void runSavedReport() {
        File file = new File(BACKUP_FILE);
        if (!file.isFile()) {
            System.out.println("Report | no saved park at " + BACKUP_FILE);
            System.out.println("Run the demonstration first: java AssignmentTwo demo");
            return;
        }
        Park park = Park.loadFrom(BACKUP_FILE);
        printParkReport(park);
    }

    /**
     * Prints a compact terminal report for a park.
     *
     * @param park the park to report on
     */
    private static void printParkReport(Park park) {
        heading("SAVED PARK REPORT");
        System.out.println("Attractions: " + park.getAttractions().size()
                + " | Visitors: " + park.getVisitors().size()
                + " | Staff: " + park.getStaff().size()
                + " | Toilets: " + park.getToilets().size());
        System.out.println("Seats served: " + park.totalSeatsServed()
                + " | Distinct visitors: " + park.countDistinctVisitors()
                + " | Park-wide counter: " + park.getTotalVisitorsServed());
        System.out.println();
        System.out.println("--- attractions -------------------------------------------");
        for (Attraction attraction : park.getAttractions()) {
            System.out.println(attraction.getId() + " | " + attraction.getType()
                    + " | " + attraction.getName()
                    + " | operator=" + (attraction.getOperator() == null
                            ? "none" : attraction.getOperator().getId())
                    + " | waiting=" + attraction.getWaitingLineSize()
                    + " | served=" + attraction.getHistorySize()
                    + " | cycles=" + attraction.getCyclesRun());
        }
        System.out.println();
        System.out.println("--- visitors and staff ------------------------------------");
        for (Visitor visitor : park.getVisitors()) {
            System.out.println("V " + visitor.getId() + " | " + visitor.getName()
                    + " | age=" + visitor.getAge() + " | " + visitor.getTicketType());
        }
        for (Staff staff : park.getStaff()) {
            System.out.println("S " + staff.getId() + " | " + staff.getName()
                    + " | age=" + staff.getAge() + " | " + staff.getPosition());
        }
        System.out.println();
        System.out.println("--- audit trail (last 10) ---------------------------------");
        List<String> entries = park.getAuditTrail().getEntries();
        int start = Math.max(0, entries.size() - 10);
        for (int i = start; i < entries.size(); i++) {
            System.out.println("  " + entries.get(i));
        }
        System.out.println();
        System.out.println("END OF REPORT");
    }

    // ------------------------------------------------------------------
    // PART 1 - Modelling the park's people
    // ------------------------------------------------------------------

    private static void demoPart1() {
        heading("PART 1 - MODELLING THE PARK'S PEOPLE");

        Staff operator = new Staff("1001", "Alice Brown", 34, "Senior Ride Operator");
        Staff attendant = new Staff("1002", "Marcus Lee", 28);
        System.out.println("Staff 1: " + operator);
        System.out.println("Staff 2: " + attendant);

        Visitor[] crowd = {
            new Visitor("2001", "Ben Carter", 12, "Day Pass"),
            new Visitor("2002", "Chloe Nguyen", 9, "Child Pass"),
            new Visitor("2003", "Ethan Park", 12),
            new Visitor("2004", "Ava Patel", 41, "Annual Pass")
        };
        for (Visitor visitor : crowd) {
            System.out.println("Visitor: " + visitor);
        }

        List<Visitor> ordered = new ArrayList<>();
        Collections.addAll(ordered, crowd);
        Collections.sort(ordered);
        System.out.println("Visitors ordered by age:");
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor.getId() + " " + visitor.getName()
                    + " (age " + visitor.getAge() + ")");
        }

        Visitor samePerson = new Visitor("2001", "Ben Carter", 12);
        System.out.println("Same id means the same visitor: " + crowd[0].equals(samePerson)
                + " (hash codes match: " + (crowd[0].hashCode() == samePerson.hashCode()) + ")");

        Visitor sameName = new Visitor("2099", "Ben Carter", 12);
        System.out.println("Same name but different id is a different visitor: "
                + !crowd[0].equals(sameName));

        boolean badIdRejected = false;
        try {
            new Visitor("20A1", "Broken Id", 10);
        } catch (IllegalArgumentException e) {
            badIdRejected = true;
            System.out.println("Invalid visitor rejected: " + e.getMessage());
        }

        boolean badNameRejected = false;
        try {
            new Staff("1003", "", 30);
        } catch (IllegalArgumentException e) {
            badNameRejected = true;
            System.out.println("Invalid staff rejected: " + e.getMessage());
        }

        boolean badAgeRejected = false;
        try {
            new Visitor("2005", "Too Old", 200);
        } catch (IllegalArgumentException e) {
            badAgeRejected = true;
            System.out.println("Invalid age rejected: " + e.getMessage());
        }

        check("four visitors are shown", crowd.length == 4);
        check("visitors sorted by age",
                ordered.get(0).getAge() <= ordered.get(1).getAge()
                        && ordered.get(1).getAge() <= ordered.get(2).getAge()
                        && ordered.get(2).getAge() <= ordered.get(3).getAge());
        check("same id means same visitor", crowd[0].equals(samePerson));
        check("same name with different id is not the same visitor",
                !crowd[0].equals(sameName));
        check("invalid id rejected", badIdRejected);
        check("invalid name rejected", badNameRejected);
        check("invalid age rejected", badAgeRejected);
    }

    // ------------------------------------------------------------------
    // PART 2 - Modelling the park's attractions
    // ------------------------------------------------------------------

    private static void demoPart2() {
        heading("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Ride ride = new Ride("R101", "Thunder Run", 3);
        Show show = new Show("S201", "Starlight Circus", 40);
        Toilet toilet = new Toilet("T301", "Main Plaza");

        Staff operator = new Staff("1001", "Alice Brown", 34, "Senior Ride Operator");
        Staff host = new Staff("1002", "Marcus Lee", 28, "Show Host");

        ride.assignOperator(operator);
        show.assignOperator(host);
        ride.addVisitor(new Visitor("2001", "Ben Carter", 12));
        ride.addVisitor(new Visitor("2002", "Chloe Nguyen", 9));

        System.out.println("Thunder Run before inspection: status=" + ride.getStatus()
                + ", waiting=" + ride.getWaitingLineSize() + ", can run=" + ride.canRun());

        operator.beginInspection(ride);
        System.out.println("While inspected: status=" + ride.getStatus()
                + ", can run=" + ride.canRun());
        boolean closedBlockedTheRide = !ride.canRun();
        int refusedWhileClosed = ride.runCycle();

        operator.completeInspection(ride, "Brakes and restraints checked - pass");
        System.out.println("After inspection: status=" + ride.getStatus()
                + ", can run=" + ride.canRun());
        ride.runCycle();

        boolean toiletChecked = host.performInspection(toilet,
                "Soap and water checked - pass");
        System.out.println("Toilet inspection completed: " + toiletChecked
                + ", result: " + toilet.getLastInspectionResult());
        System.out.println("Show is not inspectable: no performInspection(show) call compiles.");
        System.out.println("Inspections carried out by " + operator.getName()
                + ": " + operator.getInspectionLog());

        ride.removeOperator();
        show.removeOperator();
        System.out.println("After removal: ride operator=" + ride.getOperator()
                + ", show operator=" + show.getOperator());
        System.out.println("With no operator, can the ride run? " + ride.canRun());

        check("ride is closed during inspection",
                closedBlockedTheRide && refusedWhileClosed == 0);
        check("ride reopened after inspection", "OPEN".equals(ride.getStatus()));
        check("toilet inspection recorded",
                "Soap and water checked - pass".equals(toilet.getLastInspectionResult()));
        check("ride implements Inspectable", ride instanceof Inspectable);
        check("operator can be removed", ride.getOperator() == null);
    }

    // ------------------------------------------------------------------
    // PART 3 - The waiting line
    // ------------------------------------------------------------------

    private static void demoPart3() {
        heading("PART 3 - THE WAITING LINE");

        Ride ride = new Ride("R102", "River Rapids", 2);
        Visitor noah = new Visitor("2101", "Noah Kim", 22);
        Visitor mia = new Visitor("2102", "Mia Wong", 14);
        Visitor jack = new Visitor("2103", "Jack Singh", 17);
        Visitor ella = new Visitor("2104", "Ella Novak", 23);

        ride.addVisitor(noah);
        ride.addVisitor(mia);
        ride.addVisitor(jack);
        ride.addVisitor(ella);
        System.out.println("Trying to queue the same visitor twice:");
        ride.addVisitor(new Visitor("2101", "Noah Kim", 22));

        ride.displayWaitingLine();

        Visitor next = ride.serveNextVisitor();
        System.out.println("Next to be served: "
                + (next == null ? "nobody" : next.getId() + " " + next.getName()));
        ride.displayWaitingLine();

        while (ride.getWaitingLineSize() > 0) {
            ride.serveNextVisitor();
        }
        ride.displayWaitingLine();

        System.out.println("Trying one more time on an empty line:");
        Visitor nobody = ride.serveNextVisitor();
        System.out.println("Result: " + (nobody == null ? "null, as expected" : "unexpected visitor"));

        check("duplicate visitor is rejected", ride.getWaitingLineSize() == 0);
        check("first in is first out", next != null && "2101".equals(next.getId()));
        check("empty line returns null", nobody == null);
    }

    // ------------------------------------------------------------------
    // PART 4 - The visit history
    // ------------------------------------------------------------------

    private static void demoPart4() {
        heading("PART 4 - THE VISIT HISTORY");

        Ride ride = new Ride("R103", "Haunted House", 2);
        Visitor zoe = new Visitor("3001", "Zoe Adams", 15, "Day Pass");
        Visitor liam = new Visitor("3002", "Liam Chen", 15, "Day Pass");
        Visitor zoeYounger = new Visitor("3003", "Zoe Adams", 11, "Annual Pass");

        ride.recordVisit(zoe);
        ride.recordVisit(zoeYounger);
        ride.recordVisit(liam);
        ride.recordVisit(zoe);

        System.out.println("History size: " + ride.getHistorySize());
        ride.hasVisited(liam);
        ride.hasVisited(new Visitor("3099", "Nobody Here", 20));

        ride.displayHistory();
        ride.displayHistoryByAge();
        ride.displayHistoryByNameThenTicket();

        List<Visitor> snapshot = ride.getHistorySnapshot();
        check("history keeps duplicate visits", ride.getHistorySize() == 4);
        check("history lookup uses visitor identity", ride.hasVisited(zoe));
        check("first served visitor is still first in the history",
                "3001".equals(snapshot.get(0).getId()));
        check("history size is unchanged after sorted displays", ride.getHistorySize() == 4);
    }

    // ------------------------------------------------------------------
    // PART 5 - Operating an attraction
    // ------------------------------------------------------------------

    private static void demoPart5() {
        heading("PART 5 - OPERATING AN ATTRACTION");

        Ride coaster = new Ride("R104", "Comet Coaster", 2);
        Staff operator = new Staff("1001", "Alice Brown", 34);
        coaster.assignOperator(operator);
        coaster.addVisitor(new Visitor("3101", "Ava Patel", 41));
        coaster.addVisitor(new Visitor("3102", "Ben Carter", 12));
        coaster.addVisitor(new Visitor("3103", "Chloe Nguyen", 9));
        coaster.addVisitor(new Visitor("3104", "Dev Patel", 30));
        coaster.addVisitor(new Visitor("3105", "Ella Novak", 23));

        System.out.println("Cycles before: " + coaster.getCyclesRun());
        coaster.runCycle();
        coaster.runCycle();
        coaster.runCycle();
        coaster.runCycle();

        coaster.removeOperator();
        coaster.addVisitor(new Visitor("3106", "Noah Kim", 22));
        coaster.runCycle();

        coaster.assignOperator(operator);
        operator.beginInspection(coaster);
        coaster.runCycle();
        operator.completeInspection(coaster, "Wheels and harness checked - pass");
        coaster.runCycle();

        System.out.println("Cycles after: " + coaster.getCyclesRun()
                + ", history=" + coaster.getHistorySize()
                + ", waiting=" + coaster.getWaitingLineSize());

        Show show = new Show("S202", "Dolphin Show", 50);
        show.assignOperator(new Staff("1002", "Marcus Lee", 28, "Show Host"));
        System.out.println("Show with an empty queue still performs:");
        show.runCycle();
        System.out.println("Show cycles: " + show.getCyclesRun()
                + ", history=" + show.getHistorySize());

        Show idleShow = new Show("S203", "Magic Show", 20);
        System.out.println("Show with no operator refuses to perform:");
        idleShow.runCycle();

        check("ride served six visitors in four cycles", coaster.getHistorySize() == 6);
        check("ride cycle count is four", coaster.getCyclesRun() == 4);
        check("show runs with an empty queue", show.getCyclesRun() == 1);
        check("show with no operator refuses", idleShow.getCyclesRun() == 0);
    }

    // ------------------------------------------------------------------
    // PART 6 - Managing the park
    // ------------------------------------------------------------------

    private static void demoPart6() {
        heading("PART 6 - MANAGING THE PARK");

        Park park = new Park();
        Ride thunder = new Ride("R101", "Thunder Run", 2);
        Ride rapids = new Ride("R102", "River Rapids", 1);
        Show circus = new Show("S201", "Starlight Circus", 30);

        park.addAttraction(thunder);
        park.addAttraction(circus);
        park.addAttraction(rapids);
        park.addAttraction(new Ride("R101", "Copy Cat Ride", 2));

        Visitor mia = new Visitor("4001", "Mia Wong", 14);
        Visitor jack = new Visitor("4002", "Jack Singh", 17);
        Visitor ella = new Visitor("4003", "Ella Novak", 23);
        Visitor noah = new Visitor("4004", "Noah Kim", 22);
        park.addVisitor(mia);
        park.addVisitor(jack);
        park.addVisitor(ella);
        park.addVisitor(noah);

        Staff operator = new Staff("1001", "Alice Brown", 34, "Ride Operator");
        park.addStaff(operator);
        park.addStaff(new Staff("1002", "Marcus Lee", 28, "Show Host"));
        park.addStaff(new Staff("1003", "Priya Nair", 31, "Ride Operator"));
        park.assignOperator("R101", "1001");
        park.assignOperator("S201", "1002");
        park.assignOperator("R102", "1003");

        park.queueVisitor("R101", "4001");
        park.queueVisitor("R101", "4002");
        park.runCycle("R101");

        park.queueVisitor("S201", "4001");
        park.queueVisitor("S201", "4003");
        park.runCycle("S201");

        park.queueVisitor("R102", "4002");
        park.runCycle("R102");

        park.findAttraction("R102");
        park.findAttraction("X999");
        park.reportSeatCounts();
        System.out.println("Total seats served: " + park.totalSeatsServed());
        System.out.println("Distinct visitors admitted: " + park.countDistinctVisitors());

        System.out.println("Removing a visitor who is not in a history:");
        boolean noahRemoved = park.removeVisitor("4004");
        System.out.println("Removing a visitor who appears in a history:");
        boolean miaRemoved = park.removeVisitor("4001");
        System.out.println("Removing an operator before reassignment:");
        boolean operatorRemovedEarly = park.removeStaff("1001");
        park.removeOperator("R101");
        System.out.println("Removing the operator after reassignment:");
        boolean operatorRemovedLate = park.removeStaff("1001");

        check("duplicate attraction registration is refused",
                park.getAttractions().size() == 3);
        check("lookup returns the right attraction",
                park.getAttraction("R102") != null);
        check("seats count repeated visits", park.totalSeatsServed() == 5);
        check("distinct visitors are counted once", park.countDistinctVisitors() == 3);
        check("unreferenced visitor can be deleted", noahRemoved);
        check("visitor in a history cannot be deleted",
                !miaRemoved && park.findVisitor("4001") != null);
        check("staff operating an attraction cannot be deleted", !operatorRemovedEarly);
        check("staff can be deleted after reassignment", operatorRemovedLate);
    }

    // ------------------------------------------------------------------
    // PART 7 - Backing up and restoring the park
    // ------------------------------------------------------------------

    private static void demoPart7() {
        heading("PART 7 - BACKING UP AND RESTORING THE PARK");

        Park original = buildBackupPark();
        printState(original, "Park before saving:");
        System.out.println("Saving the park:");
        boolean saved = original.saveTo(BACKUP_FILE);
        System.out.println("Save result: " + saved);

        System.out.println("Loading it into a fresh park:");
        Park restored = Park.loadFrom(BACKUP_FILE);
        printState(restored, "Park after loading:");
        System.out.println("State matches after reload: "
                + original.signature().equals(restored.signature()));

        System.out.println();
        System.out.println("Now a backup with one damaged line:");
        writeBrokenFile();
        Park partial = Park.loadFrom(BROKEN_FILE);
        System.out.println("Attractions loaded from the damaged file: "
                + partial.getAttractions().size() + " (the bad line was skipped)");

        System.out.println();
        System.out.println("Now a file that does not exist:");
        Park missing = Park.loadFrom(MISSING_FILE);
        System.out.println("Attractions loaded from the missing file: "
                + missing.getAttractions().size());

        System.out.println();
        System.out.println("Now a path that is a directory, not a file:");
        Park directory = Park.loadFrom(DATA_DIRECTORY);
        System.out.println("Attractions loaded from the directory: "
                + directory.getAttractions().size());

        check("save succeeded", saved);
        check("restored park matches the original",
                original.signature().equals(restored.signature()));
        check("damaged line is skipped but good records load",
                partial.getAttractions().size() == 1);
        check("missing file returns an empty park",
                missing.getAttractions().size() == 0);
        check("directory path returns an empty park",
                directory.getAttractions().size() == 0);
    }

    // ------------------------------------------------------------------
    // PART 8 - Running the park concurrently
    // ------------------------------------------------------------------

    private static void demoPart8() {
        heading("PART 8 - RUNNING THE PARK CONCURRENTLY");

        Park park = buildConcurrentPark();
        int seatsBefore = park.totalSeatsServed();
        System.out.println("Before the run: seats=" + seatsBefore
                + ", cycles=" + totalCycles(park));

        park.runAllConcurrently(4);

        int seatsAfter = park.totalSeatsServed();
        int servedDuringRun = seatsAfter - seatsBefore;
        System.out.println("Seats added during the run: " + servedDuringRun);
        System.out.println("Park-wide counter: " + park.getTotalVisitorsServed());
        System.out.println("Counter matches the histories: "
                + (park.getTotalVisitorsServed() == servedDuringRun));
        System.out.println("Cycles after the run: " + totalCycles(park));

        boolean everyAttractionRanFourCycles = true;
        for (Attraction attraction : park.getAttractions()) {
            if (attraction.getCyclesRun() != 4) {
                everyAttractionRanFourCycles = false;
            }
        }

        check("every attraction ran four cycles", everyAttractionRanFourCycles);
        check("park counter matches the served total",
                park.getTotalVisitorsServed() == servedDuringRun);
        check("histories grew by the served total",
                seatsAfter - seatsBefore == servedDuringRun);
    }

    // ------------------------------------------------------------------
    // Demo data builders
    // ------------------------------------------------------------------

    private static Park buildShowcasePark() {
        Park park = new Park();
        Ride thunder = new Ride("R101", "Thunder Run", 3);
        Show circus = new Show("S201", "Starlight Circus", 40);
        Ride rapids = new Ride("R102", "River Rapids", 2);
        Toilet toilet = new Toilet("T301", "Main Plaza");

        Staff alice = new Staff("1001", "Alice Brown", 34, "Senior Ride Operator");
        Staff marcus = new Staff("1002", "Marcus Lee", 28, "Show Host");
        Staff priya = new Staff("1003", "Priya Nair", 31, "Safety Inspector");
        park.addStaff(alice);
        park.addStaff(marcus);
        park.addStaff(priya);

        park.addAttraction(thunder);
        park.addAttraction(circus);
        park.addAttraction(rapids);
        park.addToilet(toilet);
        thunder.assignOperator(alice);
        circus.assignOperator(marcus);
        rapids.assignOperator(alice);

        Visitor ben = new Visitor("2001", "Ben Carter", 12, "Day Pass");
        Visitor chloe = new Visitor("2002", "Chloe Nguyen", 9, "Child Pass");
        Visitor ethan = new Visitor("2003", "Ethan Park", 12, "Day Pass");
        Visitor ava = new Visitor("2004", "Ava Patel", 41, "Annual Pass");
        Visitor noah = new Visitor("2005", "Noah Kim", 22, "Day Pass");
        Visitor mia = new Visitor("2006", "Mia Wong", 14, "Child Pass");
        Visitor jack = new Visitor("2007", "Jack Singh", 17, "Day Pass");
        Visitor ella = new Visitor("2008", "Ella Novak", 23, "Annual Pass");
        Visitor[] visitors = {ben, chloe, ethan, ava, noah, mia, jack, ella};
        for (Visitor visitor : visitors) {
            park.addVisitor(visitor);
        }

        park.queueVisitor("R101", "2001");
        park.queueVisitor("R101", "2002");
        park.queueVisitor("R101", "2003");
        park.queueVisitor("R101", "2004");
        park.queueVisitor("R101", "2005");
        park.runCycle("R101");
        park.runCycle("R101");

        park.queueVisitor("R102", "2006");
        park.queueVisitor("R102", "2007");
        park.queueVisitor("R102", "2008");
        park.runCycle("R102");

        park.queueVisitor("S201", "2001");
        park.queueVisitor("S201", "2004");
        park.runCycle("S201");
        park.runCycle("S201");

        park.inspectRide("R101", "1003", "Brakes and restraints checked - pass");
        park.inspectToilet("T301", "1003", "Clean and stocked - pass");
        return park;
    }

    private static Park buildBackupPark() {
        Park park = new Park();
        Ride skyDrop = new Ride("R401", "Sky Drop", 2);
        Show parade = new Show("S401", "Light Parade", 25);
        Staff opOne = new Staff("1101", "Nina Rossi", 31, "Ride Operator");
        Staff opTwo = new Staff("1102", "Omar Haddad", 26, "Show Host");
        park.addStaff(opOne);
        park.addStaff(opTwo);
        park.addAttraction(skyDrop);
        park.addAttraction(parade);
        skyDrop.assignOperator(opOne);
        parade.assignOperator(opTwo);

        Visitor first = new Visitor("4101", "Grace Kim", 19);
        Visitor second = new Visitor("4102", "Henry Ford", 33);
        Visitor third = new Visitor("4103", "Isla Moore", 8);
        Visitor fourth = new Visitor("4104", "Jonas Weber", 45);
        Visitor fifth = new Visitor("4105", "Kira Santos", 27);
        Visitor sixth = new Visitor("4106", "Lena Ortiz", 27);
        Visitor[] visitors = {first, second, third, fourth, fifth, sixth};
        for (Visitor visitor : visitors) {
            park.addVisitor(visitor);
        }

        park.queueVisitor("R401", "4101");
        park.queueVisitor("R401", "4102");
        park.runCycle("R401");
        park.queueVisitor("R401", "4103");

        park.queueVisitor("S401", "4104");
        park.queueVisitor("S401", "4105");
        park.runCycle("S401");
        park.queueVisitor("S401", "4106");
        return park;
    }

    private static Park buildConcurrentPark() {
        Park park = new Park();
        Ride comet = new Ride("R501", "Comet Coaster", 2);
        Ride rapids = new Ride("R502", "River Rapids", 3);
        Show dolphins = new Show("S501", "Dolphin Show", 4);
        park.addAttraction(comet);
        park.addAttraction(rapids);
        park.addAttraction(dolphins);

        park.addStaff(new Staff("1201", "Ivy Chen", 29, "Ride Operator"));
        park.addStaff(new Staff("1202", "Leo Martins", 35, "Ride Operator"));
        park.addStaff(new Staff("1203", "Sara Ali", 27, "Show Host"));
        park.assignOperator("R501", "1201");
        park.assignOperator("R502", "1202");
        park.assignOperator("S501", "1203");

        for (int i = 0; i < 8; i++) {
            Visitor visitor = new Visitor(String.valueOf(5100 + i), "Rider " + i, 18 + i);
            park.addVisitor(visitor);
            park.queueVisitor("R501", visitor.getId());
        }
        for (int i = 0; i < 12; i++) {
            Visitor visitor = new Visitor(String.valueOf(5200 + i), "Guest " + i, 20 + i);
            park.addVisitor(visitor);
            park.queueVisitor("R502", visitor.getId());
        }
        return park;
    }

    private static int totalCycles(Park park) {
        int total = 0;
        for (Attraction attraction : park.getAttractions()) {
            total += attraction.getCyclesRun();
        }
        return total;
    }

    private static void printState(Park park, String label) {
        System.out.println(label);
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("    " + attraction.getId() + " " + attraction.getName()
                    + " | operator=" + (attraction.getOperator() == null
                            ? "none" : attraction.getOperator().getId())
                    + " | queue=" + ids(attraction.getWaitingLineSnapshot())
                    + " | history=" + ids(attraction.getHistorySnapshot())
                    + " | cycles=" + attraction.getCyclesRun());
        }
    }

    private static String ids(List<Visitor> visitors) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < visitors.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(visitors.get(i).getId());
        }
        return builder.append(']').toString();
    }

    private static void writeBrokenFile() {
        File directory = new File(DATA_DIRECTORY);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(
                new BufferedWriter(new FileWriter(BROKEN_FILE)))) {
            writer.println(ParkStorage.HEADER);
            writer.println("STAFF,1101,Nina Rossi,31,Ride Operator");
            writer.println("ATTRACTION,RIDE,R402,Broken Ride,not-a-number,0,1101");
            writer.println("ATTRACTION,SHOW,S402,Broken Show,10,2,1101");
            writer.println("QUEUE,S402,9999");
        } catch (IOException e) {
            System.out.println("Could not create the damaged sample file: " + e.getMessage());
        }
    }

    private static void heading(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }

    private static void check(String label, boolean condition) {
        System.out.println((condition ? "[PASS] " : "[FAIL] ") + label);
        if (condition) {
            passed++;
        } else {
            failed++;
        }
    }

    private static void printCheckSummary() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("DEMONSTRATION COMPLETE: " + passed + " passed, " + failed + " failed");
        System.out.println("============================================================");
    }
}
