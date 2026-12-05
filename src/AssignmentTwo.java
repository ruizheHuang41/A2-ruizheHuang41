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
 * This class starts the theme park demonstration. The park has no screen and no
 * menus, so this class creates the objects, exercises every part of the system and
 * prints the results to the console; the console output is the only window into
 * the running system.
 *
 * <p>The main method is divided into eight commented parts, one for each part of
 * the assessment brief:</p>
 *
 * <ol>
 *   <li>modelling the park's people,</li>
 *   <li>modelling the park's attractions and their capabilities,</li>
 *   <li>the waiting line,</li>
 *   <li>the visit history,</li>
 *   <li>operating an attraction,</li>
 *   <li>managing the park,</li>
 *   <li>backing up and restoring the park,</li>
 *   <li>running several attractions concurrently.</li>
 * </ol>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "A2-ruizheHuang41-park-backup.txt"; // the file that holds a saved park

    private static final String MISSING_FILE = "A2-ruizheHuang41-missing-backup.txt"; // a file that is never created

    private static final String CORRUPTED_FILE = "A2-ruizheHuang41-corrupted-backup.txt"; // a file with bad lines

    /**
     * Starts the whole demonstration.
     *
     * @param args command line arguments, which this demonstration does not use
     */
    public static void main(String[] args) {
        printProgramBanner();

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

        System.out.println();
        System.out.println("End of the demonstration.");

        // ===== Optional interactive console (added at the teacher's request) =====
        offerInteractiveConsole(args);
    }

    /**
     * Offers the optional interactive console after the scripted demonstration.
     * The demonstration never needs input, so the console is opened only when the
     * user asks for it: either by passing the argument "interactive" or by typing
     * "i" at the prompt. When no keyboard input is available, the prompt is
     * skipped and the program ends normally.
     *
     * @param args the command line arguments of the program
     */
    private static void offerInteractiveConsole(String[] args) {
        boolean interactiveRequested = false; // true when the console was asked for on the command line
        for (String argument : args) {
            if ("interactive".equalsIgnoreCase(argument)) {
                interactiveRequested = true;
            }
        }
        Scanner consoleScanner = new Scanner(System.in); // the scanner that the console uses
        if (interactiveRequested == false) {
            System.out.println();
            System.out.println("------------------------------------------------------------");
            System.out.println("Optional interactive console:");
            System.out.println("type i and press Enter to open it, or press Enter to finish.");
            System.out.print("> ");
            boolean inputAvailable;
            try {
                inputAvailable = consoleScanner.hasNextLine();
            } catch (IllegalStateException exception) {
                inputAvailable = false;
            }
            if (inputAvailable == false) {
                System.out.println();
                System.out.println("(No keyboard input is available, so the demonstration ends here.)");
                return;
            }
            String answer = consoleScanner.nextLine().trim();
            if (answer.equalsIgnoreCase("i") == false) {
                System.out.println("(Interactive console skipped.)");
                return;
            }
        }
        new InteractiveConsole(consoleScanner).start();
    }

    /**
     * Demonstrates Part 1: creates staff members and visitors, prints every detail
     * of them, orders the visitors by age, shows that two visitor objects that
     * describe the same person are equal, and shows that an invalid identifier is
     * rejected.
     */
    private static void demonstratePeople() {
        printSection("Part 1 - Modelling the park's people");

        Staff rideOperator = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff showHost = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff inspector = new Staff("503", "Grace Kim", 29, "Safety Inspector");

        Visitor miaChen = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19); // uses the default ticket type
        Visitor noahBrooks = new Visitor("1004", "Noah Brooks", 45, "Family Pass");

        System.out.println("Staff members:");
        System.out.println("  " + rideOperator);
        System.out.println("  " + showHost);
        System.out.println("  " + inspector);

        System.out.println("Visitors:");
        System.out.println("  " + miaChen);
        System.out.println("  " + liamPatel);
        System.out.println("  " + avaNguyen);
        System.out.println("  " + noahBrooks);

        System.out.println("Visitors ordered by age, youngest first:");
        List<Visitor> visitorsByAge = new ArrayList<>();
        visitorsByAge.add(miaChen);
        visitorsByAge.add(liamPatel);
        visitorsByAge.add(avaNguyen);
        visitorsByAge.add(noahBrooks);
        Collections.sort(visitorsByAge);
        int position = 1; // the place of the visitor in the sorted list
        for (Visitor visitor : visitorsByAge) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }

        System.out.println("Two visitor objects that describe the same person:");
        Visitor sameMiaChen = new Visitor("1001", "Mia Chen", 22, "Annual Pass");
        System.out.println("  equals: " + miaChen.equals(sameMiaChen) + ", hash codes equal: "
                + (miaChen.hashCode() == sameMiaChen.hashCode()));

        System.out.println("An invalid identifier is rejected instead of being stored:");
        try {
            Visitor brokenVisitor = new Visitor("12a3", "Broken Visitor", 30, "Day Pass");
            System.out.println("  unexpectedly created " + brokenVisitor);
        } catch (IllegalArgumentException exception) {
            System.out.println("  rejected: " + exception.getMessage());
        }
    }

    /**
     * Demonstrates Part 2: creates a ride, a show and a toilet, assigns and removes
     * an operator, inspects a ride and a toilet through the shared contract, and
     * shows that the inspected object is closed while the inspection is underway.
     */
    private static void demonstrateAttractions() {
        printSection("Part 2 - Modelling the park's attractions and their capabilities");

        Ride thunderRun = new Ride("201", "Thunder Run", 3);
        Show starlightCircus = new Show("301", "Starlight Circus", 5, 45);
        Toilet northGateToilet = new Toilet("401", "North Gate");

        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff graceKim = new Staff("503", "Grace Kim", 29, "Safety Inspector");

        System.out.println("The attraction family and the facility:");
        System.out.println(thunderRun);
        System.out.println(starlightCircus);
        System.out.println(northGateToilet);

        System.out.println("Assigning and removing an operator:");
        thunderRun.assignOperator(danaLee);
        starlightCircus.assignOperator(omarHaddad);
        System.out.println("  the show operator is: " + starlightCircus.getOperator().getPersonName());
        starlightCircus.removeOperator();
        System.out.println("  after removal the show operator is: "
                + (starlightCircus.getOperator() == null ? "none" : starlightCircus.getOperator().getPersonName()));
        starlightCircus.assignOperator(omarHaddad);

        System.out.println("Inspecting a ride, and showing that it is closed while the inspection runs:");
        System.out.println("  ride open before the inspection: " + thunderRun.isOpen());
        graceKim.beginInspection(thunderRun);
        System.out.println("  ride open during the inspection: " + thunderRun.isOpen());
        System.out.println("  inspection status during the inspection: " + thunderRun.getInspectionStatus());
        graceKim.completeInspection(thunderRun, "Passed - brakes and restraints checked");
        System.out.println("  ride open after the inspection: " + thunderRun.isOpen());
        System.out.println("  inspection status after the inspection: " + thunderRun.getInspectionStatus());

        System.out.println("Inspecting a toilet through the same contract:");
        System.out.println("  toilet open before the inspection: " + northGateToilet.isOpen());
        graceKim.beginInspection(northGateToilet);
        System.out.println("  toilet open during the inspection: " + northGateToilet.isOpen());
        graceKim.completeInspection(northGateToilet, "Clean and fully stocked");
        System.out.println("  toilet open after the inspection: " + northGateToilet.isOpen());
        System.out.println("  inspection status: " + northGateToilet.getInspectionStatus());

        System.out.println("A show is not inspectable, because it only has performers on a stage:");
        System.out.println("  is the show inspectable? " + (starlightCircus instanceof Inspectable));

        System.out.println("One staff method inspects a ride and a toilet without knowing which is which:");
        Inspectable[] itemsToInspect = { thunderRun, northGateToilet };
        for (Inspectable itemToInspect : itemsToInspect) {
            graceKim.performInspection(itemToInspect);
        }
    }

    /**
     * Demonstrates Part 3: adds several visitors to a waiting line, displays the
     * line, removes the visitor who should be served next, displays the line again,
     * and shows what happens when the line is empty.
     */
    private static void demonstrateWaitingLine() {
        printSection("Part 3 - The waiting line");

        Ride merryGoRound = new Ride("202", "Merry-Go-Round", 2);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        merryGoRound.assignOperator(danaLee);

        Visitor miaChen = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19);

        System.out.println("Three visitors join the line in the order Mia, Liam, Ava:");
        merryGoRound.addVisitorToLine(miaChen);
        merryGoRound.addVisitorToLine(liamPatel);
        merryGoRound.addVisitorToLine(avaNguyen);
        merryGoRound.displayWaitingLine();

        System.out.println("The visitor who should be served next is removed from the front:");
        Visitor nextVisitor = merryGoRound.removeNextVisitor();
        System.out.println("  the visitor taken from the line is: "
                + (nextVisitor == null ? "none" : nextVisitor.getPersonName()
                        + " (ID " + nextVisitor.getPersonIdentifier() + ")"));
        merryGoRound.displayWaitingLine();

        System.out.println("An empty line cannot give up a visitor:");
        Ride quietCoaster = new Ride("213", "Quiet Coaster", 1);
        quietCoaster.assignOperator(danaLee);
        quietCoaster.removeNextVisitor();
    }

    /**
     * Demonstrates Part 4: records several visitors in the visit history, searches
     * for a visitor, reports how many visitors the history holds, and displays the
     * history in three orders: by service order, by age and by name then identifier.
     */
    private static void demonstrateVisitHistory() {
        printSection("Part 4 - The visit history");

        Ride hauntedHouse = new Ride("204", "Haunted House", 3);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        hauntedHouse.assignOperator(danaLee);

        Visitor miaChen = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19);
        Visitor noahBrooks = new Visitor("1004", "Noah Brooks", 45, "Family Pass");
        Visitor secondMiaChen = new Visitor("1005", "Mia Chen", 27); // a different person with the same name

        System.out.println("Recording visitors in the visit history (Mia is served twice):");
        hauntedHouse.recordVisit(miaChen);
        hauntedHouse.recordVisit(liamPatel);
        hauntedHouse.recordVisit(avaNguyen);
        hauntedHouse.recordVisit(miaChen);
        hauntedHouse.recordVisit(secondMiaChen);
        hauntedHouse.displayVisitHistory();

        System.out.println("Searching for visitors in the history:");
        hauntedHouse.hasVisited(miaChen);
        Visitor sameMiaChen = new Visitor("1001", "Mia Chen", 22, "Annual Pass");
        hauntedHouse.hasVisited(sameMiaChen);
        hauntedHouse.hasVisited(noahBrooks);
        System.out.println("  the history holds " + hauntedHouse.getVisitorsServedCount() + " record(s).");

        System.out.println("The same history presented in the two extra orders:");
        hauntedHouse.displayVisitHistoryByAge();
        hauntedHouse.displayVisitHistoryByName();

        System.out.println("The history itself is still in the order of service:");
        hauntedHouse.displayVisitHistory();
    }

    /**
     * Demonstrates Part 5: runs cycles of a ride and of a show, shows the waiting
     * line, the visit history and the number of cycles before and after, includes a
     * ride refusing to run for each of the three reasons, and shows a show going
     * ahead to an empty house.
     */
    private static void demonstrateRunningAttractions() {
        printSection("Part 5 - Operating an attraction");

        Ride riverRapids = new Ride("205", "River Rapids", 2);
        Show sunsetParade = new Show("302", "Sunset Parade", 2, 30);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff graceKim = new Staff("503", "Grace Kim", 29, "Safety Inspector");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19);
        Visitor noahBrooks = new Visitor("1004", "Noah Brooks", 45, "Family Pass");
        Visitor sofiaRossi = new Visitor("1007", "Sofia Rossi", 28, "Day Pass");

        System.out.println("A ride refuses to run when no operator is assigned:");
        riverRapids.runCycle();
        riverRapids.assignOperator(danaLee);

        System.out.println("A ride refuses to run when nobody is waiting:");
        riverRapids.runCycle();

        System.out.println("Three visitors join the line, and the ride runs its first cycle:");
        riverRapids.addVisitorToLine(liamPatel);
        riverRapids.addVisitorToLine(avaNguyen);
        riverRapids.addVisitorToLine(noahBrooks);
        System.out.println("  before the cycle: waiting " + riverRapids.getWaitingLineSize()
                + ", served " + riverRapids.getVisitorsServedCount()
                + ", cycles " + riverRapids.getCycleCount() + ".");
        riverRapids.runCycle();
        System.out.println("  after the cycle: waiting " + riverRapids.getWaitingLineSize()
                + ", served " + riverRapids.getVisitorsServedCount()
                + ", cycles " + riverRapids.getCycleCount() + ".");
        riverRapids.displayWaitingLine();

        System.out.println("A ride refuses to run while it is closed for an inspection:");
        graceKim.beginInspection(riverRapids);
        riverRapids.runCycle();
        graceKim.completeInspection(riverRapids, "Passed - water pumps checked");

        System.out.println("After the inspection the ride serves the remaining visitor:");
        riverRapids.runCycle();
        riverRapids.displayVisitHistory();
        riverRapids.displayWaitingLine();
        System.out.println("  final counts: waiting " + riverRapids.getWaitingLineSize()
                + ", served " + riverRapids.getVisitorsServedCount()
                + ", cycles " + riverRapids.getCycleCount() + ".");

        System.out.println("A show refuses to run without an operator:");
        sunsetParade.runCycle();
        sunsetParade.assignOperator(omarHaddad);

        System.out.println("A show performs even when nobody is waiting:");
        sunsetParade.runCycle();
        sunsetParade.addVisitorToLine(sofiaRossi);
        sunsetParade.runCycle();
        sunsetParade.displayVisitHistory();
        System.out.println("  the show has run " + sunsetParade.getCycleCount() + " cycle(s) today.");
    }

    /**
     * Demonstrates Part 6: registers several attractions, looks one up by its
     * identifier, reports the seats that each attraction has served, and reports the
     * number of distinct visitors across the whole park.
     */
    private static void demonstrateManagingThePark() {
        printSection("Part 6 - Managing the park");

        ThemePark park = new ThemePark();
        Ride dragonCoaster = new Ride("206", "Dragon Coaster", 3);
        Show magicShow = new Show("303", "Magic Show", 4, 40);
        Ride teaCups = new Ride("207", "Tea Cups", 2);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff graceKim = new Staff("503", "Grace Kim", 29, "Safety Inspector");
        Visitor miaChen = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19);
        Visitor noahBrooks = new Visitor("1004", "Noah Brooks", 45, "Family Pass");
        Visitor ethanWu = new Visitor("1006", "Ethan Wu", 35, "Annual Pass");
        Visitor sofiaRossi = new Visitor("1007", "Sofia Rossi", 28, "Day Pass");

        System.out.println("Registering three attractions, and refusing a duplicate identifier:");
        park.registerAttraction(dragonCoaster);
        park.registerAttraction(magicShow);
        park.registerAttraction(teaCups);
        park.registerAttraction(dragonCoaster);

        dragonCoaster.assignOperator(danaLee);
        magicShow.assignOperator(omarHaddad);
        teaCups.assignOperator(graceKim);

        dragonCoaster.addVisitorToLine(miaChen);
        dragonCoaster.addVisitorToLine(liamPatel);
        dragonCoaster.addVisitorToLine(avaNguyen);
        dragonCoaster.addVisitorToLine(noahBrooks);
        dragonCoaster.runCycle();
        dragonCoaster.runCycle();

        magicShow.addVisitorToLine(miaChen);
        magicShow.addVisitorToLine(ethanWu);
        magicShow.runCycle();

        teaCups.addVisitorToLine(sofiaRossi);
        teaCups.runCycle();

        System.out.println("Finding an attraction directly by its identifier:");
        park.lookUpAttraction("206");
        park.lookUpAttraction("999");

        System.out.println("How busy each attraction has been:");
        park.printAttractionReport();

        System.out.println("Counting different visitors across the whole park (Mia visited two attractions):");
        park.countDistinctVisitors();
    }

    /**
     * Demonstrates Part 7: builds a park with several attractions, some waiting
     * visitors and some served visitors, saves it to a file, loads it into a fresh
     * park and compares the details, then checks that a missing file and a
     * corrupted file are reported without crashing the program.
     */
    private static void demonstrateBackupAndRestore() {
        printSection("Part 7 - Backing up and restoring the park");

        ThemePark parkToSave = new ThemePark();
        Ride wildMouse = new Ride("208", "Wild Mouse", 2);
        Show fireworks = new Show("304", "Fireworks", 3, 20);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        Visitor miaChen = new Visitor("1001", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1002", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1003", "Ava Nguyen", 19);
        Visitor noahBrooks = new Visitor("1004", "Noah Brooks", 45, "Family Pass");
        Visitor hanaSato = new Visitor("1009", "Hana Sato", 52, "Annual Pass");
        Visitor omarAli = new Visitor("1010", "Omar Ali", 40, "Day Pass");
        Visitor emmaWilson = new Visitor("1011", "Emma Wilson", 24, "Day Pass");

        parkToSave.registerAttraction(wildMouse);
        parkToSave.registerAttraction(fireworks);
        wildMouse.assignOperator(danaLee);
        fireworks.assignOperator(omarHaddad);

        wildMouse.recordVisit(miaChen);
        wildMouse.recordVisit(liamPatel);
        wildMouse.addVisitorToLine(hanaSato);
        wildMouse.addVisitorToLine(omarAli);
        wildMouse.runCycle();
        wildMouse.addVisitorToLine(noahBrooks);

        fireworks.recordVisit(avaNguyen);
        fireworks.addVisitorToLine(emmaWilson);

        System.out.println("Saving the park to one text file:");
        boolean saved = ParkFileStore.savePark(parkToSave, BACKUP_FILE);
        System.out.println("  save succeeded: " + saved);

        System.out.println("Reading the file into a fresh park:");
        ParkRestoreResult restoreResult = ParkFileStore.loadPark(BACKUP_FILE);
        ThemePark restoredPark = restoreResult.getRestoredPark();
        System.out.println("  file read: " + restoreResult.wasFileRead()
                + ", attractions restored: " + restoreResult.getAttractionsRestored()
                + ", visitors restored: " + restoreResult.getVisitorsRestored()
                + ", lines skipped: " + restoreResult.getLinesSkipped());

        Attraction restoredRide = restoredPark.findAttraction("208");
        Attraction restoredShow = restoredPark.findAttraction("304");
        if (restoredRide == null || restoredShow == null) {
            System.out.println("  the restore failed, so the comparison cannot continue.");
            return;
        }
        System.out.println("  comparing the original park with the restored park:");
        printMatch("ride name", "Wild Mouse", restoredRide.getAttractionName());
        printMatch("ride visitors per cycle", 2, restoredRide.getVisitorsPerCycle());
        printMatch("ride cycles", wildMouse.getCycleCount(), restoredRide.getCycleCount());
        printMatch("ride operator", "501", restoredRide.getOperator() == null
                ? "none" : restoredRide.getOperator().getPersonIdentifier());
        printMatch("ride waiting visitor ids", formatVisitorIdentifiers(wildMouse.getWaitingVisitors()),
                formatVisitorIdentifiers(restoredRide.getWaitingVisitors()));
        printMatch("ride history visitor ids", formatVisitorIdentifiers(wildMouse.getVisitHistory()),
                formatVisitorIdentifiers(restoredRide.getVisitHistory()));
        printMatch("show operator", "502", restoredShow.getOperator() == null
                ? "none" : restoredShow.getOperator().getPersonIdentifier());
        printMatch("show waiting visitor ids", formatVisitorIdentifiers(fireworks.getWaitingVisitors()),
                formatVisitorIdentifiers(restoredShow.getWaitingVisitors()));
        printMatch("show history visitor ids", formatVisitorIdentifiers(fireworks.getVisitHistory()),
                formatVisitorIdentifiers(restoredShow.getVisitHistory()));
        printMatch("show cycles", fireworks.getCycleCount(), restoredShow.getCycleCount());

        System.out.println("Trying to read a file that does not exist:");
        ParkRestoreResult missingResult = ParkFileStore.loadPark(MISSING_FILE);
        System.out.println("  file read: " + missingResult.wasFileRead()
                + ", attractions restored: " + missingResult.getAttractionsRestored()
                + ", message: " + missingResult.getMessage());

        System.out.println("Trying to read a file that contains malformed lines:");
        writeCorruptedBackupFile();
        ParkRestoreResult corruptedResult = ParkFileStore.loadPark(CORRUPTED_FILE);
        System.out.println("  attractions restored: " + corruptedResult.getAttractionsRestored()
                + ", visitors restored: " + corruptedResult.getVisitorsRestored()
                + ", lines skipped: " + corruptedResult.getLinesSkipped());
        Attraction survivingAttraction = corruptedResult.getRestoredPark().findAttraction("211");
        System.out.println("  the good attraction survived the bad lines: " + (survivingAttraction != null));
    }

    /**
     * Demonstrates Part 8: runs three attractions at the same time on a pool of
     * worker threads, has every attraction update one park-wide tally as it serves
     * visitors, waits until all of the work has finished, and reports the final
     * total.
     */
    private static void demonstrateConcurrentPark() {
        printSection("Part 8 - Running the park concurrently");

        ThemePark park = new ThemePark();
        Ride comet = new Ride("209", "Comet", 2);
        Ride teaCups = new Ride("210", "Tea Cups", 1);
        Show laserShow = new Show("305", "Laser Show", 3, 25);
        Staff danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        Staff omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        Staff graceKim = new Staff("503", "Grace Kim", 29, "Safety Inspector");

        park.registerAttraction(comet);
        park.registerAttraction(teaCups);
        park.registerAttraction(laserShow);
        comet.assignOperator(danaLee);
        teaCups.assignOperator(graceKim);
        laserShow.assignOperator(omarHaddad);

        Visitor miaChen = new Visitor("1101", "Mia Chen", 22, "Day Pass");
        Visitor liamPatel = new Visitor("1102", "Liam Patel", 31, "Annual Pass");
        Visitor avaNguyen = new Visitor("1103", "Ava Nguyen", 19);
        Visitor noahBrooks = new Visitor("1104", "Noah Brooks", 45, "Family Pass");
        Visitor ethanWu = new Visitor("1105", "Ethan Wu", 35, "Annual Pass");
        Visitor sofiaRossi = new Visitor("1106", "Sofia Rossi", 28, "Day Pass");
        Visitor hanaSato = new Visitor("1107", "Hana Sato", 52, "Annual Pass");
        Visitor omarAli = new Visitor("1108", "Omar Ali", 40, "Day Pass");
        Visitor emmaWilson = new Visitor("1109", "Emma Wilson", 24, "Day Pass");
        Visitor jackThompson = new Visitor("1110", "Jack Thompson", 60, "Annual Pass");
        Visitor lucasMeyer = new Visitor("1111", "Lucas Meyer", 12, "Child Pass");
        Visitor miaChenTwo = new Visitor("1112", "Mia Chen", 27, "Day Pass");

        comet.addVisitorToLine(miaChen);
        comet.addVisitorToLine(liamPatel);
        comet.addVisitorToLine(avaNguyen);
        comet.addVisitorToLine(noahBrooks);
        comet.addVisitorToLine(ethanWu);
        comet.addVisitorToLine(sofiaRossi);

        teaCups.addVisitorToLine(hanaSato);
        teaCups.addVisitorToLine(omarAli);
        teaCups.addVisitorToLine(emmaWilson);
        teaCups.addVisitorToLine(jackThompson);

        laserShow.addVisitorToLine(lucasMeyer);
        laserShow.addVisitorToLine(miaChenTwo);

        System.out.println("Starting the concurrent run with three worker threads.");
        System.out.println("  every attraction updates the same park-wide tally as it serves visitors,"
                + " so the messages below are interleaved.");
        System.out.println("  " + park.formatVisitorsServedAcrossPark());

        ExecutorService workerPool = Executors.newFixedThreadPool(3); // a pool that reuses three worker threads
        List<Future<Integer>> results = new ArrayList<>(); // the result of each attraction's task
        results.add(workerPool.submit(new AttractionCycleTask(comet, 3, park, 40)));
        results.add(workerPool.submit(new AttractionCycleTask(teaCups, 4, park, 40)));
        results.add(workerPool.submit(new AttractionCycleTask(laserShow, 2, park, 40)));
        workerPool.shutdown(); // no new tasks are accepted, but the submitted tasks still run

        boolean allTasksFinished;
        try {
            allTasksFinished = workerPool.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt(); // remember that this thread was interrupted
            allTasksFinished = false;
            System.out.println("[Concurrent] the main thread was interrupted while waiting.");
        }
        System.out.println("  all tasks finished within ten seconds: " + allTasksFinished);

        int totalReportedByTasks = 0; // the sum of what the three tasks say they served
        try {
            for (Future<Integer> result : results) {
                totalReportedByTasks += result.get();
            }
        } catch (InterruptedException | ExecutionException exception) {
            System.out.println("[Concurrent] a task result could not be read: " + exception.getMessage());
        }

        System.out.println("  " + park.formatVisitorsServedAcrossPark());
        System.out.println("  the three tasks report " + totalReportedByTasks + " served visitor(s) in total.");
        System.out.println("  the park-wide tally and the task total match: "
                + (totalReportedByTasks == park.getVisitorsServedAcrossPark()));
        System.out.println("  cycles run: comet " + comet.getCycleCount()
                + ", tea cups " + teaCups.getCycleCount()
                + ", laser show " + laserShow.getCycleCount() + ".");
    }

    /**
     * Writes a small backup file that contains two good lines and four bad ones, so
     * the reader can show that one bad line does not cost the rest of the park.
     */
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
            System.out.println("[Backup] the corrupted test file could not be written: "
                    + exception.getMessage() + ".");
        }
    }

    /**
     * Prints one comparison between the original park and the restored park.
     *
     * @param label the name of the value that is compared
     * @param expectedValue the value that came from the original park
     * @param actualValue the value that came from the restored park
     */
    private static void printMatch(String label, Object expectedValue, Object actualValue) {
        boolean valuesMatch = expectedValue == null ? actualValue == null : expectedValue.equals(actualValue);
        System.out.println("    " + label + ": expected " + expectedValue + ", actual " + actualValue
                + " -> " + (valuesMatch ? "MATCH" : "DIFFERENT"));
    }

    /**
     * Builds a short text of the identifiers of a list of visitors, for example
     * "[1001, 1002]".
     *
     * @param visitors the visitors whose identifiers should be written
     * @return the identifiers written as one short text
     */
    private static String formatVisitorIdentifiers(List<Visitor> visitors) {
        StringBuilder identifiers = new StringBuilder("[");
        for (int index = 0; index < visitors.size(); index++) {
            if (index > 0) {
                identifiers.append(", ");
            }
            identifiers.append(visitors.get(index).getPersonIdentifier());
        }
        return identifiers.append("]").toString();
    }

    /**
     * Prints the title of the whole demonstration.
     */
    private static void printProgramBanner() {
        System.out.println("PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("Theme park attraction and visitor management system");
        System.out.println("A scripted demonstration in eight parts; every action is logged below.");
    }

    /**
     * Prints the heading of one of the eight parts of the demonstration.
     *
     * @param title the title of the part
     */
    private static void printSection(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }

    /**
     * This task runs several cycles of one attraction on a worker thread and adds
     * the visitors that it serves to the park-wide tally. A small pause between the
     * cycles makes the work of the three attractions overlap, so the interleaved
     * console output shows that they really run at the same time.
     */
    private static final class AttractionCycleTask implements Callable<Integer> {

        private final Attraction attraction; // the attraction that this task runs

        private final int cyclesToRun; // the number of cycles that this task should try to run

        private final ThemePark park; // the park that holds the shared tally

        private final long pauseMilliseconds; // the pause between two cycles, so the tasks overlap

        /**
         * Creates one task for one attraction.
         *
         * @param attraction the attraction that this task runs
         * @param cyclesToRun the number of cycles that this task should try to run
         * @param park the park that holds the shared tally
         * @param pauseMilliseconds the pause between two cycles in milliseconds
         */
        private AttractionCycleTask(Attraction attraction, int cyclesToRun, ThemePark park,
                long pauseMilliseconds) {
            this.attraction = attraction;
            this.cyclesToRun = cyclesToRun;
            this.park = park;
            this.pauseMilliseconds = pauseMilliseconds;
        }

        /**
         * Runs the cycles of one attraction and returns the number of visitors that
         * this task served. Every cycle adds its visitors to the park-wide tally, so
         * the tally is updated by the attractions themselves as they run.
         *
         * @return the number of visitors served by this task
         */
        @Override
        public Integer call() {
            int servedByThisTask = 0; // the number of visitors served by this task
            for (int cycle = 0; cycle < cyclesToRun; cycle++) {
                int servedThisCycle = attraction.runCycle(); // the visitors served by one cycle
                servedByThisTask += servedThisCycle;
                park.recordVisitorsServed(servedThisCycle);
                try {
                    Thread.sleep(pauseMilliseconds);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt(); // remember that this task was interrupted
                    System.out.println("[Concurrent] " + attraction.getAttractionLabel()
                            + " stopped early because its thread was interrupted.");
                    break;
                }
            }
            System.out.println("[Concurrent] " + attraction.getAttractionLabel() + " finished its task after "
                    + "serving " + servedByThisTask + " visitor(s).");
            return servedByThisTask;
        }
    }
}
