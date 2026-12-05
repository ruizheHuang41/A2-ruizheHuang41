import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Runs the eight-part theme park demonstration and the optional interactive
 * console. Every action is logged, because the console is the only window into
 * the running system.
 *
 * @author Ruizhe Huang
 * @version 1.1
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "A2-ruizheHuang41-park-backup.txt";
    private static final String MISSING_FILE = "A2-ruizheHuang41-missing-backup.txt";
    private static final String CORRUPTED_FILE = "A2-ruizheHuang41-corrupted-backup.txt";

    /** Runs the eight parts and then offers the optional console. */
    public static void main(String[] args) {
        System.out.println("PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("Theme park attraction and visitor management system");

        // ===== Part 1 - Modelling the park's people =====
        demonstratePeople();

        // ===== Part 2 - Modelling the park's attractions and their capabilities =====
        demonstrateAttractions();

        // ===== Part 3 - The waiting line =====
        demonstrateWaitingLine();

        // ===== Part 4 - The visit history =====
        demonstrateVisitHistory();

        // ===== Part 5 - Operating an attraction =====
        demonstrateRunningAttractions();

        // ===== Part 6 - Managing the park =====
        demonstrateManagingThePark();

        // ===== Part 7 - Backing up and restoring the park =====
        demonstrateBackupAndRestore();

        // ===== Part 8 - Running the park concurrently =====
        demonstrateConcurrentPark();

        System.out.println("\nEnd of the demonstration.");
        offerInteractiveConsole(args);
    }

    /** Opens the menu only when the program is started with the argument "interactive". */
    private static void offerInteractiveConsole(String[] args) {
        for (String argument : args) {
            if ("interactive".equalsIgnoreCase(argument)) {
                new InteractiveConsole(new Scanner(System.in)).start();
                return;
            }
        }
        System.out.println("For the optional menu, use the interactive run configuration "
                + "or pass the argument: interactive");
    }

    /** Prints the people, orders visitors by age, shows equality and rejects a bad identifier. */
    private static void demonstratePeople() {
        printSection("Part 1 - Modelling the park's people");
        Staff dana = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omar = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff grace = new Staff("503", "Grace Kim", 29, "Safety Inspector");
        Visitor mia = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liam = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor ava = new Visitor("1003", "Ava Nguyen", 19);
        Visitor noah = new Visitor("1004", "Noah Brooks", 45, "Family Pass");

        System.out.println("Staff members:");
        for (Staff staff : new Staff[] {dana, omar, grace}) {
            System.out.println("  " + staff);
        }
        System.out.println("Visitors:");
        Visitor[] visitors = {mia, liam, ava, noah};
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        List<Visitor> ordered = new ArrayList<>();
        for (Visitor visitor : visitors) {
            ordered.add(visitor);
        }
        Collections.sort(ordered);
        System.out.println("Visitors ordered by age, youngest first:");
        for (int index = 0; index < ordered.size(); index++) {
            System.out.println("  " + (index + 1) + ". " + ordered.get(index));
        }

        Visitor sameMia = new Visitor("1001", "Mia Chen", 22, "Annual Pass");
        System.out.println("Two objects for the same person: equals=" + mia.equals(sameMia)
                + ", same hash=" + (mia.hashCode() == sameMia.hashCode()));

        try {
            new Visitor("12a3", "Broken Visitor", 30, "Day Pass");
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid identifier rejected: " + exception.getMessage());
        }
    }

    /** Shows the attraction family, operator changes and the inspection contract. */
    private static void demonstrateAttractions() {
        printSection("Part 2 - Modelling the park's attractions and their capabilities");
        Ride ride = new Ride("201", "Thunder Run", 3);
        Show show = new Show("301", "Starlight Circus", 5, 45);
        Toilet toilet = new Toilet("401", "North Gate");
        Staff dana = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omar = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff grace = new Staff("503", "Grace Kim", 29, "Safety Inspector");

        System.out.println(ride);
        System.out.println(show);
        System.out.println(toilet);

        ride.assignOperator(dana);
        show.assignOperator(omar);
        System.out.println("Show operator: " + show.getOperator().getPersonName());
        show.removeOperator();
        System.out.println("After removal: "
                + (show.getOperator() == null ? "none" : show.getOperator().getPersonName()));
        show.assignOperator(omar);

        System.out.println("Ride open before inspection: " + ride.isOpen());
        grace.beginInspection(ride);
        System.out.println("Ride during inspection: open=" + ride.isOpen()
                + ", status=" + ride.getInspectionStatus());
        grace.completeInspection(ride, "Passed - brakes and restraints");
        System.out.println("Ride after inspection: open=" + ride.isOpen()
                + ", status=" + ride.getInspectionStatus());

        grace.beginInspection(toilet);
        System.out.println("Toilet during inspection: open=" + toilet.isOpen());
        grace.completeInspection(toilet, "Clean and fully stocked");
        System.out.println("Toilet after inspection: open=" + toilet.isOpen()
                + ", status=" + toilet.getInspectionStatus());

        System.out.println("Is a show inspectable? " + (show instanceof Inspectable));
        Inspectable[] items = {ride, toilet};
        for (Inspectable item : items) {
            grace.performInspection(item);
        }
    }

    /** Adds visitors to a line, displays it, serves the front visitor and shows the empty case. */
    private static void demonstrateWaitingLine() {
        printSection("Part 3 - The waiting line");
        Ride carousel = new Ride("202", "Merry-Go-Round", 2);
        carousel.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        carousel.addVisitorToLine(new Visitor("1001", "Mia Chen", 22, "Day Pass"));
        carousel.addVisitorToLine(new Visitor("1002", "Liam Patel", 31, "Annual Pass"));
        carousel.addVisitorToLine(new Visitor("1003", "Ava Nguyen", 19));
        carousel.displayWaitingLine();
        Visitor next = carousel.removeNextVisitor();
        System.out.println("Served next: " + (next == null ? "none" : next.getPersonName()));
        carousel.displayWaitingLine();

        Ride empty = new Ride("213", "Quiet Coaster", 1);
        empty.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        System.out.println("An empty line cannot serve anybody:");
        empty.removeNextVisitor();
    }

    /** Records visits, searches the history, counts it and displays it in three orders. */
    private static void demonstrateVisitHistory() {
        printSection("Part 4 - The visit history");
        Ride haunted = new Ride("204", "Haunted House", 3);
        haunted.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        Visitor mia = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor secondMia = new Visitor("1005", "Mia Chen", 27);
        haunted.recordVisit(mia);
        haunted.recordVisit(new Visitor("1002", "Liam Patel", 31, "Annual Pass"));
        haunted.recordVisit(new Visitor("1003", "Ava Nguyen", 19));
        haunted.recordVisit(mia);
        haunted.recordVisit(secondMia);
        haunted.displayVisitHistory();

        System.out.println("Searching the history:");
        haunted.hasVisited(mia);
        haunted.hasVisited(new Visitor("1001", "Mia Chen", 22, "Annual Pass"));
        haunted.hasVisited(new Visitor("1004", "Noah Brooks", 45, "Family Pass"));
        System.out.println("Visitors in the history: " + haunted.getVisitorsServedCount());

        System.out.println("The same history in two extra orders:");
        haunted.displayVisitHistoryByAge();
        haunted.displayVisitHistoryByName();
        System.out.println("The history keeps the service order:");
        haunted.displayVisitHistory();
    }

    /** Runs cycles, shows the counters, the three refusals and an empty show. */
    private static void demonstrateRunningAttractions() {
        printSection("Part 5 - Operating an attraction");
        Ride ride = new Ride("205", "River Rapids", 2);
        Show show = new Show("302", "Sunset Parade", 2, 30);
        Staff dana = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omar = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff grace = new Staff("503", "Grace Kim", 29, "Safety Inspector");

        System.out.println("Ride without an operator:");
        ride.runCycle();
        ride.assignOperator(dana);
        System.out.println("Ride with an empty line:");
        ride.runCycle();

        ride.addVisitorToLine(new Visitor("1002", "Liam Patel", 31, "Annual Pass"));
        ride.addVisitorToLine(new Visitor("1003", "Ava Nguyen", 19));
        ride.addVisitorToLine(new Visitor("1004", "Noah Brooks", 45, "Family Pass"));
        System.out.println("Before the cycle: waiting=" + ride.getWaitingLineSize()
                + ", served=" + ride.getVisitorsServedCount() + ", cycles=" + ride.getCycleCount());
        ride.runCycle();
        System.out.println("After the cycle: waiting=" + ride.getWaitingLineSize()
                + ", served=" + ride.getVisitorsServedCount() + ", cycles=" + ride.getCycleCount());
        ride.displayWaitingLine();

        grace.beginInspection(ride);
        System.out.println("Ride while closed for inspection:");
        ride.runCycle();
        grace.completeInspection(ride, "Passed - water pumps");
        ride.runCycle();
        ride.displayVisitHistory();

        System.out.println("Show without an operator:");
        show.runCycle();
        show.assignOperator(omar);
        System.out.println("Show with an empty house:");
        show.runCycle();
        show.addVisitorToLine(new Visitor("1007", "Sofia Rossi", 28, "Day Pass"));
        show.runCycle();
        show.displayVisitHistory();
        System.out.println("The show has run " + show.getCycleCount() + " cycle(s).");
    }

    /** Registers attractions, looks one up, reports seats and counts distinct visitors. */
    private static void demonstrateManagingThePark() {
        printSection("Part 6 - Managing the park");
        ThemePark park = new ThemePark();
        Ride dragon = new Ride("206", "Dragon Coaster", 3);
        Show magic = new Show("303", "Magic Show", 4, 40);
        Ride cups = new Ride("207", "Tea Cups", 2);
        Visitor mia = new Visitor("1001", "Mia Chen", 22, "Day Pass");

        park.registerAttraction(dragon);
        park.registerAttraction(magic);
        park.registerAttraction(cups);
        System.out.println("Registering the same identifier again:");
        park.registerAttraction(dragon);

        dragon.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        magic.assignOperator(new Staff("502", "Omar Haddad", 41, "Show Host"));
        cups.assignOperator(new Staff("503", "Grace Kim", 29, "Safety Inspector"));

        dragon.addVisitorToLine(mia);
        dragon.addVisitorToLine(new Visitor("1002", "Liam Patel", 31, "Annual Pass"));
        dragon.addVisitorToLine(new Visitor("1003", "Ava Nguyen", 19));
        dragon.addVisitorToLine(new Visitor("1004", "Noah Brooks", 45, "Family Pass"));
        dragon.runCycle();
        dragon.runCycle();

        magic.addVisitorToLine(mia);
        magic.addVisitorToLine(new Visitor("1006", "Ethan Wu", 35, "Annual Pass"));
        magic.runCycle();

        cups.addVisitorToLine(new Visitor("1007", "Sofia Rossi", 28, "Day Pass"));
        cups.runCycle();

        System.out.println("Finding an attraction by identifier:");
        park.lookUpAttraction("206");
        park.lookUpAttraction("999");
        park.printAttractionReport();
        System.out.println("Mia visited two attractions, so seats and people differ:");
        park.countDistinctVisitors();
    }

    /** Saves a park, restores it, compares the details and shows the two failure cases. */
    private static void demonstrateBackupAndRestore() {
        printSection("Part 7 - Backing up and restoring the park");
        ThemePark original = new ThemePark();
        Ride ride = new Ride("208", "Wild Mouse", 2);
        Show show = new Show("304", "Fireworks", 3, 20);
        original.registerAttraction(ride);
        original.registerAttraction(show);
        ride.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        show.assignOperator(new Staff("502", "Omar Haddad", 41, "Show Host"));

        ride.recordVisit(new Visitor("1001", "Mia Chen", 22, "Day Pass"));
        ride.recordVisit(new Visitor("1002", "Liam Patel", 31, "Annual Pass"));
        ride.addVisitorToLine(new Visitor("1009", "Hana Sato", 52, "Annual Pass"));
        ride.addVisitorToLine(new Visitor("1010", "Omar Ali", 40, "Day Pass"));
        ride.runCycle();
        ride.addVisitorToLine(new Visitor("1004", "Noah Brooks", 45, "Family Pass"));
        show.recordVisit(new Visitor("1003", "Ava Nguyen", 19));
        show.addVisitorToLine(new Visitor("1011", "Emma Wilson", 24, "Day Pass"));

        System.out.println("Saving the park:");
        System.out.println("  saved: " + ParkFileStore.savePark(original, BACKUP_FILE));
        ParkRestoreResult result = ParkFileStore.loadPark(BACKUP_FILE);
        ThemePark restored = result.getRestoredPark();
        System.out.println("  restored " + result.getAttractionsRestored() + " attraction(s), "
                + result.getVisitorsRestored() + " visitor(s), skipped " + result.getLinesSkipped() + " line(s)");

        Attraction restoredRide = restored.findAttraction("208");
        Attraction restoredShow = restored.findAttraction("304");
        if (restoredRide == null || restoredShow == null) {
            System.out.println("The restore failed, so the comparison stops.");
            return;
        }
        Object[][] checks = {
            {"ride name", "Wild Mouse", restoredRide.getAttractionName()},
            {"ride batch size", 2, restoredRide.getVisitorsPerCycle()},
            {"ride cycles", ride.getCycleCount(), restoredRide.getCycleCount()},
            {"ride operator", "501", operatorIdentifier(restoredRide)},
            {"ride waiting ids", formatVisitorIdentifiers(ride.getWaitingVisitors()),
                formatVisitorIdentifiers(restoredRide.getWaitingVisitors())},
            {"ride history ids", formatVisitorIdentifiers(ride.getVisitHistory()),
                formatVisitorIdentifiers(restoredRide.getVisitHistory())},
            {"show operator", "502", operatorIdentifier(restoredShow)},
            {"show waiting ids", formatVisitorIdentifiers(show.getWaitingVisitors()),
                formatVisitorIdentifiers(restoredShow.getWaitingVisitors())},
            {"show history ids", formatVisitorIdentifiers(show.getVisitHistory()),
                formatVisitorIdentifiers(restoredShow.getVisitHistory())},
            {"show cycles", show.getCycleCount(), restoredShow.getCycleCount()}
        };
        for (Object[] check : checks) {
            printMatch((String) check[0], check[1], check[2]);
        }

        System.out.println("Missing file:");
        ParkRestoreResult missing = ParkFileStore.loadPark(MISSING_FILE);
        System.out.println("  read=" + missing.wasFileRead() + ", attractions="
                + missing.getAttractionsRestored());
        System.out.println("Corrupted file:");
        writeCorruptedBackupFile();
        ParkRestoreResult corrupted = ParkFileStore.loadPark(CORRUPTED_FILE);
        System.out.println("  attractions=" + corrupted.getAttractionsRestored()
                + ", visitors=" + corrupted.getVisitorsRestored()
                + ", skipped=" + corrupted.getLinesSkipped()
                + ", good attraction survived="
                + (corrupted.getRestoredPark().findAttraction("211") != null));
    }

    /** Runs three attractions on a thread pool and checks the park-wide total. */
    private static void demonstrateConcurrentPark() {
        printSection("Part 8 - Running the park concurrently");
        ThemePark park = new ThemePark();
        Ride comet = new Ride("209", "Comet", 2);
        Ride cups = new Ride("210", "Tea Cups", 1);
        Show laser = new Show("305", "Laser Show", 3, 25);
        park.registerAttraction(comet);
        park.registerAttraction(cups);
        park.registerAttraction(laser);
        comet.assignOperator(new Staff("501", "Dana Lee", 34, "Ride Operator"));
        cups.assignOperator(new Staff("503", "Grace Kim", 29, "Safety Inspector"));
        laser.assignOperator(new Staff("502", "Omar Haddad", 41, "Show Host"));

        for (Visitor visitor : new Visitor[] {
                new Visitor("1101", "Mia Chen", 22, "Day Pass"),
                new Visitor("1102", "Liam Patel", 31, "Annual Pass"),
                new Visitor("1103", "Ava Nguyen", 19),
                new Visitor("1104", "Noah Brooks", 45, "Family Pass"),
                new Visitor("1105", "Ethan Wu", 35, "Annual Pass"),
                new Visitor("1106", "Sofia Rossi", 28, "Day Pass")}) {
            comet.addVisitorToLine(visitor);
        }
        for (Visitor visitor : new Visitor[] {
                new Visitor("1107", "Hana Sato", 52, "Annual Pass"),
                new Visitor("1108", "Omar Ali", 40, "Day Pass"),
                new Visitor("1109", "Emma Wilson", 24, "Day Pass"),
                new Visitor("1110", "Jack Thompson", 60, "Annual Pass")}) {
            cups.addVisitorToLine(visitor);
        }
        for (Visitor visitor : new Visitor[] {
                new Visitor("1111", "Lucas Meyer", 12, "Child Pass"),
                new Visitor("1112", "Mia Chen", 27, "Day Pass")}) {
            laser.addVisitorToLine(visitor);
        }

        System.out.println("Three attractions run at the same time:");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<Integer>> results = new ArrayList<>();
        results.add(pool.submit(new AttractionCycleTask(comet, 3, park, 40)));
        results.add(pool.submit(new AttractionCycleTask(cups, 4, park, 40)));
        results.add(pool.submit(new AttractionCycleTask(laser, 2, park, 40)));
        pool.shutdown();
        boolean finished;
        try {
            finished = pool.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            finished = false;
        }
        int fromTasks = 0;
        try {
            for (Future<Integer> future : results) {
                fromTasks += future.get();
            }
        } catch (InterruptedException | ExecutionException exception) {
            System.out.println("A task result could not be read: " + exception.getMessage());
        }
        System.out.println("All tasks finished: " + finished);
        System.out.println(park.formatVisitorsServedAcrossPark());
        System.out.println("Tasks report " + fromTasks + " visitor(s); totals match: "
                + (fromTasks == park.getVisitorsServedAcrossPark()));
        System.out.println("Cycles: comet=" + comet.getCycleCount() + ", cups=" + cups.getCycleCount()
                + ", laser=" + laser.getCycleCount());
    }

    /** Writes a small backup with two good lines and four bad ones. */
    private static void writeCorruptedBackupFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CORRUPTED_FILE))) {
            writer.write("ATTRACTION,RIDE,211,Broken Coaster,2,1,,,,,-");
            writer.newLine();
            writer.write("ATTRACTION,RIDE,212,Bad Line");
            writer.newLine();
            writer.write("QUEUE,211,1001,Mia Chen,22,Day Pass");
            writer.newLine();
            writer.write("MYSTERY,1,2,3,4,5");
            writer.newLine();
            writer.write("QUEUE,211,1002,Liam Patel,twenty,Day Pass");
            writer.newLine();
            writer.write("QUEUE,999,1003,Ava Nguyen,19,Day Pass");
            writer.newLine();
        } catch (IOException exception) {
            System.out.println("The test file could not be written: " + exception.getMessage());
        }
    }

    /** Compares one saved value with its restored value. */
    private static void printMatch(String label, Object expected, Object actual) {
        System.out.println("  " + label + ": expected " + expected + ", actual " + actual
                + " -> " + (expected == null ? actual == null : expected.equals(actual) ? "MATCH" : "DIFFERENT"));
    }

    /** Returns the operator identifier of an attraction, or "none". */
    private static String operatorIdentifier(Attraction attraction) {
        return attraction.getOperator() == null ? "none" : attraction.getOperator().getPersonIdentifier();
    }

    /** Formats visitor identifiers as "[1001, 1002]". */
    private static String formatVisitorIdentifiers(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder("[");
        for (int index = 0; index < visitors.size(); index++) {
            if (index > 0) {
                text.append(", ");
            }
            text.append(visitors.get(index).getPersonIdentifier());
        }
        return text.append("]").toString();
    }

    /** Prints the heading of one part. */
    private static void printSection(String title) {
        System.out.println("\n============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }

    /** Runs several cycles of one attraction on a worker thread and updates the park total. */
    private static final class AttractionCycleTask implements Callable<Integer> {

        private final Attraction attraction;
        private final int cyclesToRun;
        private final ThemePark park;
        private final long pauseMilliseconds;

        private AttractionCycleTask(Attraction attraction, int cyclesToRun, ThemePark park,
                long pauseMilliseconds) {
            this.attraction = attraction;
            this.cyclesToRun = cyclesToRun;
            this.park = park;
            this.pauseMilliseconds = pauseMilliseconds;
        }

        @Override
        public Integer call() {
            int served = 0;
            for (int cycle = 0; cycle < cyclesToRun; cycle++) {
                int servedThisCycle = attraction.runCycle();
                served += servedThisCycle;
                park.recordVisitorsServed(servedThisCycle);
                try {
                    Thread.sleep(pauseMilliseconds);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("[Concurrent] " + attraction.getAttractionLabel()
                    + " served " + served + " visitor(s) in its task.");
            return served;
        }
    }
}
