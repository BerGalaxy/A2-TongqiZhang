import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the park snapshot.
 *
 * <p>The format is one record per line with comma-separated values. The first
 * value identifies the record type, which lets the loader group records before
 * it builds objects: staff and visitors first, then attractions, then the
 * queues and histories that refer to them. A hand-edited file may list records
 * in any order without breaking the restore.</p>
 *
 * <p>A file is never trusted. A missing file, a wrong field count, a number
 * that does not parse or an unknown reference is reported and skipped so one
 * bad line cannot cost the rest of the park's data.</p>
 *
 * @author Tongqi Zhang
 * @version 1.0
 */
public final class ParkStorage {

    /** First line of every snapshot, used as a simple version marker. */
    public static final String HEADER = "#PROG2004 A2 PARK DATA v1";

    private static final String STAFF = "STAFF";
    private static final String VISITOR = "VISITOR";
    private static final String TOILET = "TOILET";
    private static final String ATTRACTION = "ATTRACTION";
    private static final String QUEUE = "QUEUE";
    private static final String HISTORY = "HISTORY";

    private ParkStorage() {
        // Utility class: no instances.
    }

    /**
     * Writes the park to a text file, creating the parent directory if needed.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return {@code true} if the file was written completely
     */
    public static boolean save(Park park, String fileName) {
        if (park == null) {
            System.out.println("SAVE  | cannot save a null park");
            return false;
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("SAVE  | file name must not be blank");
            return false;
        }

        File file = new File(fileName.trim());
        File directory = file.getParentFile();
        if (directory != null && !directory.exists() && !directory.mkdirs()) {
            System.out.println("SAVE  | could not create directory " + directory.getPath());
            return false;
        }

        try (PrintWriter writer = new PrintWriter(
                new BufferedWriter(new FileWriter(file)))) {
            writer.println(HEADER);

            // People are written once each, even when they appear in several
            // queues or histories. The maps act as a last-minute primary key.
            Map<String, Staff> staffById = new HashMap<>();
            Map<String, Visitor> visitorById = new HashMap<>();
            for (Staff member : park.getStaff()) {
                staffById.put(member.getId(), member);
            }
            for (Visitor guest : park.getVisitors()) {
                visitorById.put(guest.getId(), guest);
            }
            for (Attraction attraction : park.getAttractions()) {
                if (attraction.getOperator() != null) {
                    staffById.put(attraction.getOperator().getId(), attraction.getOperator());
                }
                for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                    visitorById.put(visitor.getId(), visitor);
                }
                for (Visitor visitor : attraction.getHistorySnapshot()) {
                    visitorById.put(visitor.getId(), visitor);
                }
            }

            List<String> staffIds = new ArrayList<>(staffById.keySet());
            Collections.sort(staffIds);
            for (String id : staffIds) {
                Staff member = staffById.get(id);
                writer.println(STAFF + "," + member.getId() + "," + member.getName() + ","
                        + member.getAge() + "," + member.getPosition());
            }

            List<String> visitorIds = new ArrayList<>(visitorById.keySet());
            Collections.sort(visitorIds);
            for (String id : visitorIds) {
                Visitor visitor = visitorById.get(id);
                writer.println(VISITOR + "," + visitor.getId() + "," + visitor.getName() + ","
                        + visitor.getAge() + "," + visitor.getTicketType());
            }

            List<Toilet> toilets = new ArrayList<>(park.getToilets());
            Collections.sort(toilets, new ToiletIdComparator());
            for (Toilet toilet : toilets) {
                writer.println(TOILET + "," + toilet.getId() + "," + toilet.getLocation());
            }

            for (Attraction attraction : park.getAttractions()) {
                writer.println(ATTRACTION + "," + attraction.getType().toUpperCase() + ","
                        + attraction.getId() + "," + attraction.getName() + ","
                        + attraction.getVisitorsPerCycle() + "," + attraction.getCyclesRun() + ","
                        + (attraction.getOperator() == null
                                ? "" : attraction.getOperator().getId()));
            }

            for (Attraction attraction : park.getAttractions()) {
                if (attraction.getWaitingLineSize() > 0) {
                    StringBuilder line = new StringBuilder(QUEUE).append(',')
                            .append(attraction.getId());
                    for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                        line.append(',').append(visitor.getId());
                    }
                    writer.println(line);
                }
                if (attraction.getHistorySize() > 0) {
                    StringBuilder line = new StringBuilder(HISTORY).append(',')
                            .append(attraction.getId());
                    for (Visitor visitor : attraction.getHistorySnapshot()) {
                        line.append(',').append(visitor.getId());
                    }
                    writer.println(line);
                }
            }

            writer.flush();
            if (writer.checkError()) {
                System.out.println("SAVE  | the file could not be written completely: "
                        + file.getPath());
                return false;
            }
        } catch (IOException e) {
            System.out.println("SAVE  | could not write " + file.getPath() + ": "
                    + e.getMessage());
            return false;
        }

        System.out.println("SAVE  | park written to " + file.getPath()
                + " (" + count(park.getAttractions().size(), "attraction") + ")");
        return true;
    }

    /**
     * Reads a park from a text file. A file that cannot be read is reported and
     * an empty park is returned, so the caller always gets a usable object.
     *
     * @param fileName the file to read
     * @return the loaded park, never {@code null}
     */
    public static Park load(String fileName) {
        Park empty = new Park();
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("LOAD  | file name must not be blank");
            return empty;
        }

        File file = new File(fileName.trim());
        if (!file.exists()) {
            System.out.println("LOAD  | no backup at " + file.getPath()
                    + "; starting with an empty park");
            return empty;
        }
        if (!file.isFile()) {
            System.out.println("LOAD  | " + file.getPath() + " is not a file");
            return empty;
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("LOAD  | could not open " + file.getPath() + ": "
                    + e.getMessage());
            return empty;
        } catch (IOException e) {
            System.out.println("LOAD  | could not read " + file.getPath() + ": "
                    + e.getMessage());
            return empty;
        }

        int skipped = 0;
        int warnings = 0;

        List<Record> staffRecords = new ArrayList<>();
        List<Record> visitorRecords = new ArrayList<>();
        List<Record> toiletRecords = new ArrayList<>();
        List<Record> attractionRecords = new ArrayList<>();
        List<Record> queueRecords = new ArrayList<>();
        List<Record> historyRecords = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String[] parts = split(lines.get(i));
            if (parts == null) {
                continue;
            }
            Record record = new Record(i + 1, parts);
            switch (parts[0]) {
                case STAFF:
                    staffRecords.add(record);
                    break;
                case VISITOR:
                    visitorRecords.add(record);
                    break;
                case TOILET:
                    toiletRecords.add(record);
                    break;
                case ATTRACTION:
                    attractionRecords.add(record);
                    break;
                case QUEUE:
                    queueRecords.add(record);
                    break;
                case HISTORY:
                    historyRecords.add(record);
                    break;
                default:
                    skipped++;
                    warn(record.line, "unknown record type '" + parts[0] + "'");
                    break;
            }
        }

        Park park = new Park();
        Map<String, Staff> staffById = new HashMap<>();
        Map<String, Visitor> visitorById = new HashMap<>();
        Map<String, Attraction> attractionById = new HashMap<>();
        Map<String, Toilet> toiletById = new HashMap<>();

        for (Record record : staffRecords) {
            try {
                expect(record, 5);
                Staff staff = new Staff(record.parts[1].trim(), record.parts[2],
                        parseInt(record.parts[3], "age"), record.parts[4]);
                if (staffById.containsKey(staff.getId())) {
                    warnings++;
                    note(record.line, "duplicate staff id " + staff.getId()
                            + "; first one kept");
                } else {
                    staffById.put(staff.getId(), staff);
                    park.restoreStaff(staff);
                }
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        for (Record record : visitorRecords) {
            try {
                expect(record, 5);
                Visitor visitor = new Visitor(record.parts[1].trim(), record.parts[2],
                        parseInt(record.parts[3], "age"), record.parts[4]);
                if (visitorById.containsKey(visitor.getId())) {
                    warnings++;
                    note(record.line, "duplicate visitor id " + visitor.getId()
                            + "; first one kept");
                } else {
                    visitorById.put(visitor.getId(), visitor);
                    park.restoreVisitor(visitor);
                }
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        for (Record record : toiletRecords) {
            try {
                expect(record, 3);
                Toilet toilet = new Toilet(record.parts[1].trim(), record.parts[2]);
                if (toiletById.containsKey(toilet.getId())) {
                    warnings++;
                    note(record.line, "duplicate toilet id " + toilet.getId()
                            + "; first one kept");
                } else {
                    toiletById.put(toilet.getId(), toilet);
                    park.restoreToilet(toilet);
                }
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        for (Record record : attractionRecords) {
            try {
                expectBetween(record, 6, 7);
                String kind = record.parts[1].trim().toUpperCase();
                String id = record.parts[2].trim();
                String name = record.parts[3];
                int perCycle = parseInt(record.parts[4], "visitors per cycle");
                int cycles = parseInt(record.parts[5], "cycle count");

                Attraction attraction;
                if ("RIDE".equals(kind)) {
                    attraction = new Ride(id, name, perCycle);
                } else if ("SHOW".equals(kind)) {
                    attraction = new Show(id, name, perCycle);
                } else {
                    throw new IllegalArgumentException("unknown attraction kind '" + kind + "'");
                }
                attraction.restoreCycles(cycles);

                if (record.parts.length == 7 && !record.parts[6].trim().isEmpty()) {
                    String operatorId = record.parts[6].trim();
                    Staff operator = staffById.get(operatorId);
                    if (operator == null) {
                        warnings++;
                        note(record.line, "operator " + operatorId
                                + " not found; attraction kept without one");
                    } else {
                        attraction.restoreOperator(operator);
                    }
                }

                if (attractionById.containsKey(id)) {
                    throw new IllegalArgumentException("duplicate attraction id " + id);
                }
                attractionById.put(id, attraction);
                park.restoreAttraction(attraction);
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        for (Record record : queueRecords) {
            try {
                expectAtLeast(record, 3);
                Attraction attraction = attractionById.get(record.parts[1].trim());
                if (attraction == null) {
                    throw new IllegalArgumentException("queue refers to unknown attraction "
                            + record.parts[1]);
                }
                int added = 0;
                for (int i = 2; i < record.parts.length; i++) {
                    Visitor visitor = visitorById.get(record.parts[i].trim());
                    if (visitor == null) {
                        warnings++;
                        note(record.line, "visitor " + record.parts[i]
                                + " not found in the queue record");
                    } else {
                        attraction.restoreVisitorToLine(visitor);
                        added++;
                    }
                }
                if (added == 0) {
                    skipped++;
                }
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        for (Record record : historyRecords) {
            try {
                expectAtLeast(record, 3);
                Attraction attraction = attractionById.get(record.parts[1].trim());
                if (attraction == null) {
                    throw new IllegalArgumentException("history refers to unknown attraction "
                            + record.parts[1]);
                }
                int added = 0;
                for (int i = 2; i < record.parts.length; i++) {
                    Visitor visitor = visitorById.get(record.parts[i].trim());
                    if (visitor == null) {
                        warnings++;
                        note(record.line, "visitor " + record.parts[i]
                                + " not found in the history record");
                    } else {
                        attraction.restoreVisit(visitor);
                        added++;
                    }
                }
                if (added == 0) {
                    skipped++;
                }
            } catch (RuntimeException e) {
                skipped++;
                warn(record.line, e.getMessage());
            }
        }

        System.out.println("LOAD  | restored " + count(park.getAttractions().size(),
                "attraction") + ", " + staffById.size() + " staff and "
                + count(visitorById.size(), "visitor") + " from " + file.getName());
        if (skipped > 0 || warnings > 0) {
            System.out.println("LOAD  | skipped " + count(skipped, "line") + ", "
                    + count(warnings, "warning"));
        }
        park.getAuditTrail().record("LOAD", "park", "-", file.getName());
        park.restoreTotalVisitorsServed();
        return park;
    }

    private static String[] split(String rawLine) {
        if (rawLine == null) {
            return null;
        }
        String line = rawLine.trim();
        if (line.isEmpty() || line.startsWith("#")) {
            return null;
        }
        return line.split(",", -1);
    }

    private static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " is not a number: " + value);
        }
    }

    private static void expect(Record record, int exact) {
        int found = record.parts.length;
        if (found != exact) {
            throw new IllegalArgumentException("expected " + exact + " fields, found " + found);
        }
    }

    private static void expectBetween(Record record, int min, int max) {
        int found = record.parts.length;
        if (found < min || found > max) {
            throw new IllegalArgumentException("expected " + min + " to " + max
                    + " fields, found " + found);
        }
    }

    private static void expectAtLeast(Record record, int min) {
        int found = record.parts.length;
        if (found < min) {
            throw new IllegalArgumentException("expected at least " + min
                    + " fields, found " + found);
        }
    }

    private static void warn(int line, String message) {
        System.out.println("LOAD  | line " + line + " skipped: " + message);
    }

    private static void note(int line, String message) {
        System.out.println("LOAD  | line " + line + ": " + message);
    }

    private static String count(int amount, String singular) {
        return amount + " " + (amount == 1 ? singular : singular + "s");
    }

    /** One non-blank, non-comment line with the fields already split. */
    private static final class Record {

        private final int line;
        private final String[] parts;

        private Record(int line, String[] parts) {
            this.line = line;
            this.parts = parts;
        }
    }

    /** Sorts toilets by identifier so the snapshot is deterministic. */
    private static final class ToiletIdComparator implements java.util.Comparator<Toilet> {

        @Override
        public int compare(Toilet first, Toilet second) {
            return first.getId().compareTo(second.getId());
        }
    }
}
