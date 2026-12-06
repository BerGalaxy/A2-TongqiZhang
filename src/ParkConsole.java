import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Interactive management console for the park.
 *
 * <p>This is the operational layer: it can add and remove attractions, visitors,
 * staff and toilets, queue visitors, run cycles, inspect rides and toilets,
 * view records, save and load. It uses only {@link BufferedReader} and the
 * standard library, and every operation is delegated to {@link Park}, so the
 * console contains no business rules of its own.</p>
 *
 * <p>The assessment's eight-part scripted demonstration remains available from
 * menu option 24 and from {@code java AssignmentTwo demo}. That keeps the
 * required demonstration intact while giving the program a real, usable
 * management mode.</p>
 *
 * @author Tongqi Zhang
 * @version 1.0
 */
public final class ParkConsole {

    private final BufferedReader input;
    private Park park;
    private boolean running;

    /**
     * @param park  the park to manage
     * @param input the input stream to read commands from
     */
    public ParkConsole(Park park, BufferedReader input) {
        if (park == null) {
            throw new IllegalArgumentException("park must not be null");
        }
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }
        this.park = park;
        this.input = input;
        this.running = true;
    }

    /**
     * Runs the menu until the user exits or the input ends.
     */
    public void run() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("THEME PARK MANAGEMENT CONSOLE");
        System.out.println("============================================================");
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                running = false;
                break;
            }
            try {
                handle(Integer.parseInt(choice.trim()));
            } catch (NumberFormatException e) {
                System.out.println("CONSOLE | please enter a number from the menu");
            }
        }
        System.out.println("CONSOLE | good-bye");
    }

    /**
     * @return the park currently being managed
     */
    public Park getPark() {
        return park;
    }

    private void printMenu() {
        System.out.println();
        System.out.println("--- view records ------------------------------------------");
        System.out.println(" 1. List attractions");
        System.out.println(" 2. List visitors");
        System.out.println(" 3. List staff");
        System.out.println(" 4. List toilets");
        System.out.println(" 5. View one attraction (queue and history)");
        System.out.println(" 6. View audit trail");
        System.out.println("--- attractions -------------------------------------------");
        System.out.println(" 7. Add ride");
        System.out.println(" 8. Add show");
        System.out.println(" 9. Remove attraction");
        System.out.println("--- visitors ----------------------------------------------");
        System.out.println("10. Add visitor");
        System.out.println("11. Remove visitor");
        System.out.println("--- staff -------------------------------------------------");
        System.out.println("12. Add staff");
        System.out.println("13. Remove staff");
        System.out.println("14. Assign operator");
        System.out.println("--- operations --------------------------------------------");
        System.out.println("15. Queue a visitor");
        System.out.println("16. Run one cycle");
        System.out.println("17. Inspect a ride");
        System.out.println("18. Inspect a toilet");
        System.out.println("--- facilities --------------------------------------------");
        System.out.println("19. Add toilet");
        System.out.println("20. Remove toilet");
        System.out.println("--- records and persistence -------------------------------");
        System.out.println("21. Reports");
        System.out.println("22. Save park");
        System.out.println("23. Load park");
        System.out.println("24. Run the eight-part assessment demonstration");
        System.out.println(" 0. Exit");
    }

    private void handle(int choice) {
        switch (choice) {
            case 1:
                listAttractions();
                break;
            case 2:
                listVisitors();
                break;
            case 3:
                listStaff();
                break;
            case 4:
                listToilets();
                break;
            case 5:
                viewAttraction();
                break;
            case 6:
                viewAudit();
                break;
            case 7:
                addRide();
                break;
            case 8:
                addShow();
                break;
            case 9:
                removeAttraction();
                break;
            case 10:
                addVisitor();
                break;
            case 11:
                removeVisitor();
                break;
            case 12:
                addStaff();
                break;
            case 13:
                removeStaff();
                break;
            case 14:
                assignOperator();
                break;
            case 15:
                queueVisitor();
                break;
            case 16:
                runCycle();
                break;
            case 17:
                inspectRide();
                break;
            case 18:
                inspectToilet();
                break;
            case 19:
                addToilet();
                break;
            case 20:
                removeToilet();
                break;
            case 21:
                reports();
                break;
            case 22:
                save();
                break;
            case 23:
                load();
                break;
            case 24:
                AssignmentTwo.runDemonstration();
                this.park = Park.loadFrom(Park.DEFAULT_DATA_FILE);
                System.out.println("CONSOLE | demonstration park loaded");
                break;
            case 0:
                exit();
                break;
            default:
                System.out.println("CONSOLE | unknown option: " + choice);
                break;
        }
    }

    private void listAttractions() {
        System.out.println("CONSOLE | " + park.getAttractions().size() + " attraction(s)");
        for (Attraction attraction : park.getAttractions()) {
            Staff operator = attraction.getOperator();
            System.out.println("  " + attraction.getId() + " | " + attraction.getType()
                    + " | " + attraction.getName()
                    + " | operator=" + (operator == null ? "none" : operator.getId())
                    + " | waiting=" + attraction.getWaitingLineSize()
                    + " | served=" + attraction.getHistorySize()
                    + " | cycles=" + attraction.getCyclesRun());
        }
    }

    private void listVisitors() {
        System.out.println("CONSOLE | " + park.getVisitors().size() + " visitor(s)");
        for (Visitor visitor : park.getVisitors()) {
            System.out.println("  " + visitor.getId() + " | " + visitor.getName()
                    + " | age=" + visitor.getAge() + " | ticket=" + visitor.getTicketType());
        }
    }

    private void listStaff() {
        System.out.println("CONSOLE | " + park.getStaff().size() + " staff member(s)");
        for (Staff staff : park.getStaff()) {
            System.out.println("  " + staff.getId() + " | " + staff.getName()
                    + " | age=" + staff.getAge() + " | position=" + staff.getPosition());
        }
    }

    private void listToilets() {
        System.out.println("CONSOLE | " + park.getToilets().size() + " toilet(s)");
        for (Toilet toilet : park.getToilets()) {
            System.out.println("  " + toilet.getId() + " | " + toilet.getLocation()
                    + " | status=" + toilet.getStatus()
                    + " | last=" + toilet.getLastInspectionResult());
        }
    }

    private void viewAttraction() {
        String id = readLine("Attraction id: ");
        Attraction attraction = park.findAttraction(id);
        if (attraction == null) {
            return;
        }
        System.out.println("CONSOLE | " + attraction.getType() + " " + attraction.getName()
                + " | operator=" + (attraction.getOperator() == null
                        ? "none" : attraction.getOperator().getId())
                + " | perCycle=" + attraction.getVisitorsPerCycle()
                + " | cycles=" + attraction.getCyclesRun());
        attraction.displayWaitingLine();
        attraction.displayHistory();
    }

    private void viewAudit() {
        List<String> entries = park.getAuditTrail().getEntries();
        System.out.println("CONSOLE | audit entries: " + entries.size());
        int start = Math.max(0, entries.size() - 20);
        for (int i = start; i < entries.size(); i++) {
            System.out.println("  " + entries.get(i));
        }
    }

    private void addRide() {
        try {
            String id = readLine("Ride id (for example R101): ");
            String name = readLine("Ride name: ");
            int perCycle = readInt("Visitors per cycle: ", 1);
            boolean added = park.addAttraction(new Ride(id, name, perCycle));
            System.out.println("CONSOLE | ride added: " + added);
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void addShow() {
        try {
            String id = readLine("Show id (for example S201): ");
            String name = readLine("Show name: ");
            int perCycle = readInt("Visitors per performance: ", 1);
            boolean added = park.addAttraction(new Show(id, name, perCycle));
            System.out.println("CONSOLE | show added: " + added);
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void removeAttraction() {
        String id = readLine("Attraction id to remove: ");
        System.out.println("CONSOLE | removed: " + park.removeAttraction(id));
    }

    private void addVisitor() {
        try {
            String id = readLine("Visitor id (digits only): ");
            String name = readLine("Visitor name: ");
            int age = readInt("Age: ", 0);
            String ticket = readLine("Ticket type (blank for Day Pass): ");
            Visitor visitor = ticket == null || ticket.trim().isEmpty()
                    ? new Visitor(id, name, age)
                    : new Visitor(id, name, age, ticket);
            System.out.println("CONSOLE | visitor added: " + park.addVisitor(visitor));
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void removeVisitor() {
        String id = readLine("Visitor id to remove: ");
        boolean removed = park.removeVisitor(id);
        if (!removed) {
            System.out.println("CONSOLE | visitor was not removed; see the message above");
        }
    }

    private void addStaff() {
        try {
            String id = readLine("Staff id (digits only): ");
            String name = readLine("Staff name: ");
            int age = readInt("Age: ", 0);
            String position = readLine("Position (blank for Attendant): ");
            Staff staff = position == null || position.trim().isEmpty()
                    ? new Staff(id, name, age)
                    : new Staff(id, name, age, position);
            System.out.println("CONSOLE | staff added: " + park.addStaff(staff));
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void removeStaff() {
        String id = readLine("Staff id to remove: ");
        boolean removed = park.removeStaff(id);
        if (!removed) {
            System.out.println("CONSOLE | staff was not removed; reassign any attraction first");
        }
    }

    private void assignOperator() {
        String attractionId = readLine("Attraction id: ");
        String staffId = readLine("Staff id: ");
        System.out.println("CONSOLE | assigned: "
                + park.assignOperator(attractionId, staffId));
    }

    private void queueVisitor() {
        String attractionId = readLine("Attraction id: ");
        String visitorId = readLine("Visitor id: ");
        System.out.println("CONSOLE | queued: "
                + park.queueVisitor(attractionId, visitorId));
    }

    private void runCycle() {
        String attractionId = readLine("Attraction id: ");
        int served = park.runCycle(attractionId);
        System.out.println("CONSOLE | served: " + served);
    }

    private void inspectRide() {
        try {
            String rideId = readLine("Ride id: ");
            String staffId = readLine("Inspecting staff id: ");
            String result = readLine("Result: ");
            System.out.println("CONSOLE | inspected: "
                    + park.inspectRide(rideId, staffId, result));
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void inspectToilet() {
        try {
            String toiletId = readLine("Toilet id: ");
            String staffId = readLine("Inspecting staff id: ");
            String result = readLine("Result: ");
            System.out.println("CONSOLE | inspected: "
                    + park.inspectToilet(toiletId, staffId, result));
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void addToilet() {
        try {
            String id = readLine("Toilet id (for example T301): ");
            String location = readLine("Location: ");
            System.out.println("CONSOLE | toilet added: "
                    + park.addToilet(new Toilet(id, location)));
        } catch (IllegalArgumentException e) {
            System.out.println("CONSOLE | " + e.getMessage());
        }
    }

    private void removeToilet() {
        String id = readLine("Toilet id to remove: ");
        System.out.println("CONSOLE | removed: " + park.removeToilet(id));
    }

    private void reports() {
        park.reportSeatCounts();
        int cycles = 0;
        for (Attraction attraction : park.getAttractions()) {
            cycles += attraction.getCyclesRun();
        }
        System.out.println("CONSOLE | attractions: " + park.getAttractions().size()
                + " | visitors: " + park.getVisitors().size()
                + " | staff: " + park.getStaff().size()
                + " | toilets: " + park.getToilets().size());
        System.out.println("CONSOLE | total seats: " + park.totalSeatsServed()
                + " | distinct visitors: " + park.countDistinctVisitors()
                + " | cycles: " + cycles);
        System.out.println("CONSOLE | park-wide served counter: "
                + park.getTotalVisitorsServed());
    }

    private void save() {
        boolean saved = park.saveTo(Park.DEFAULT_DATA_FILE);
        System.out.println("CONSOLE | save: " + saved);
    }

    private void load() {
        File file = new File(Park.DEFAULT_DATA_FILE);
        if (!file.isFile()) {
            System.out.println("CONSOLE | no snapshot at " + Park.DEFAULT_DATA_FILE);
            return;
        }
        Park loaded = Park.loadFrom(Park.DEFAULT_DATA_FILE);
        if (loaded != null) {
            this.park = loaded;
            System.out.println("CONSOLE | park loaded");
        }
    }

    private void exit() {
        String answer = readLine("Save before exit? (y/n): ");
        if (answer != null && "y".equalsIgnoreCase(answer.trim())) {
            save();
        }
        running = false;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        try {
            String line = input.readLine();
            if (line == null) {
                return null;
            }
            return line.trim();
        } catch (IOException e) {
            System.out.println("CONSOLE | input error: " + e.getMessage());
            return null;
        }
    }

    private int readInt(String prompt, int fallback) {
        String line = readLine(prompt);
        if (line == null || line.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("CONSOLE | not a number: " + line + "; using " + fallback);
            return fallback;
        }
    }

    /**
     * Convenience entry point used by {@link AssignmentTwo}.
     *
     * @param park the park to manage
     */
    public static void run(Park park) {
        new ParkConsole(park, new BufferedReader(new InputStreamReader(System.in))).run();
    }
}
