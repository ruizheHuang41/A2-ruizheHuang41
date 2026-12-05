import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * This class provides an optional menu-driven console for the theme park. The
 * eight part demonstration in {@link AssignmentTwo} stays scripted and needs no
 * input; this console is an extra way to explore the same system by hand, which
 * is why it is opened only when the user asks for it.
 *
 * <p>The console builds its own small park, then offers a menu: show the
 * attractions, add a visitor to a waiting line, run one cycle, assign or remove
 * an operator, inspect a ride or a toilet, show the statistics, save the park and
 * restore it. Every choice is read with a {@link Scanner} and every value is
 * checked before it is used, so a mistyped number or a missing value does not end
 * the console.</p>
 *
 * <p>When the input ends (for example because the program was started with no
 * keyboard attached), the console closes itself instead of throwing an
 * exception, so the scripted demonstration still finishes normally.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class InteractiveConsole {

    private static final String DEFAULT_BACKUP_FILE = "A2-ruizheHuang41-console-backup.txt"; // the file used when the user does not choose one

    private final Scanner consoleScanner; // the scanner that reads the choices of the user

    private ThemePark park; // the park that the console works with

    private final Staff danaLee; // one member of staff who can operate and inspect

    private final Staff omarHaddad; // one member of staff who can operate and inspect

    private final Staff graceKim; // one member of staff who can operate and inspect

    private final Toilet northGateToilet; // the toilet that can be inspected

    /**
     * Creates the console and builds the small park that the menu works with.
     *
     * @param consoleScanner the scanner that reads the choices of the user
     * @throws IllegalArgumentException when no scanner is supplied
     */
    public InteractiveConsole(Scanner consoleScanner) {
        if (consoleScanner == null) {
            throw new IllegalArgumentException("A scanner is required to read the console choices.");
        }
        this.consoleScanner = consoleScanner;
        this.danaLee = new Staff("501", "Dana Lee", 34, "Ride Operator");
        this.omarHaddad = new Staff("502", "Omar Haddad", 41, "Show Host");
        this.graceKim = new Staff("503", "Grace Kim", 29, "Safety Inspector");
        this.northGateToilet = new Toilet("701", "North Gate");
        buildPark();
    }

    /**
     * Builds the park and puts a little starting data into it, so the first visit
     * to the menu can run a cycle immediately.
     */
    private void buildPark() {
        park = new ThemePark();
        Ride dragonCoaster = new Ride("601", "Dragon Coaster", 3);
        Ride teaCups = new Ride("602", "Tea Cups", 2);
        Show magicShow = new Show("603", "Magic Show", 4, 30);
        park.registerAttraction(dragonCoaster);
        park.registerAttraction(teaCups);
        park.registerAttraction(magicShow);
        dragonCoaster.assignOperator(danaLee);
        teaCups.assignOperator(graceKim);
        magicShow.assignOperator(omarHaddad);
        dragonCoaster.addVisitorToLine(new Visitor("1201", "Mia Chen", 22, "Day Pass"));
        magicShow.addVisitorToLine(new Visitor("1202", "Liam Patel", 31, "Annual Pass"));
    }

    /**
     * Starts the menu and keeps reading choices until the user leaves or the input
     * ends.
     */
    public void start() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("Interactive theme park console");
        System.out.println("============================================================");
        System.out.println("The park holds three attractions and one toilet. Type a menu number");
        System.out.println("and press Enter. Every action is printed as it happens.");
        try {
            boolean keepRunning = true; // false when the user chooses to leave
            while (keepRunning) {
                printMenu();
                int choice = readInt("Your choice: ", 0, 9);
                switch (choice) {
                    case 1:
                        showAttractions();
                        break;
                    case 2:
                        showAttractionDetails();
                        break;
                    case 3:
                        addVisitorToLine();
                        break;
                    case 4:
                        runOneCycle();
                        break;
                    case 5:
                        manageOperator();
                        break;
                    case 6:
                        inspectSomething();
                        break;
                    case 7:
                        showStatistics();
                        break;
                    case 8:
                        savePark();
                        break;
                    case 9:
                        restorePark();
                        break;
                    case 0:
                        keepRunning = false;
                        System.out.println("Console closed.");
                        break;
                    default:
                        System.out.println("Unknown choice.");
                        break;
                }
            }
        } catch (ConsoleClosedException exception) {
            System.out.println();
            System.out.println("(The input ended, so the interactive console closed.)");
        }
    }

    /**
     * Prints the menu of the console.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("1. Show every attraction");
        System.out.println("2. Show the waiting line and visit history of an attraction");
        System.out.println("3. Add a visitor to the waiting line of an attraction");
        System.out.println("4. Run one cycle of an attraction");
        System.out.println("5. Assign or remove the operator of an attraction");
        System.out.println("6. Inspect a ride or a toilet");
        System.out.println("7. Show the park statistics");
        System.out.println("8. Save the park to a file");
        System.out.println("9. Restore the park from a file");
        System.out.println("0. Leave the console");
    }

    /**
     * Shows every attraction with its operator, waiting line, served visitors and
     * cycles.
     */
    private void showAttractions() {
        System.out.println();
        System.out.println("The park holds " + park.getAttractionCount() + " attraction(s):");
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("  " + attraction.getAttractionLabel()
                    + " - operator " + (attraction.getOperator() == null
                            ? "none" : attraction.getOperator().getPersonName())
                    + ", per cycle " + attraction.getVisitorsPerCycle()
                    + ", waiting " + attraction.getWaitingLineSize()
                    + ", served " + attraction.getVisitorsServedCount()
                    + ", cycles " + attraction.getCycleCount());
        }
    }

    /**
     * Shows the waiting line, the visit history and the counters of one chosen
     * attraction.
     */
    private void showAttractionDetails() {
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }
        System.out.println();
        System.out.println(attraction);
        attraction.displayWaitingLine();
        attraction.displayVisitHistory();
    }

    /**
     * Reads one visitor from the keyboard and adds it to the line of a chosen
     * attraction. A visitor that breaks a rule of the model is reported and not
     * added, and the menu continues.
     */
    private void addVisitorToLine() {
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }
        String identifier = readText("Visitor identifier (digits only): ");
        String name = readText("Visitor name: ");
        int age = readInt("Visitor age: ", 0, 120);
        String ticketType = readLine("Ticket type (blank for the default): ");
        try {
            Visitor visitor;
            if (ticketType.isEmpty()) {
                visitor = new Visitor(identifier, name, age);
            } else {
                visitor = new Visitor(identifier, name, age, ticketType);
            }
            attraction.addVisitorToLine(visitor);
        } catch (IllegalArgumentException exception) {
            System.out.println("The visitor was not added: " + exception.getMessage());
        }
    }

    /**
     * Runs one cycle of a chosen attraction and prints the counters before and
     * after, so the effect of the cycle is easy to see.
     */
    private void runOneCycle() {
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }
        System.out.println();
        System.out.println("Before the cycle: waiting " + attraction.getWaitingLineSize()
                + ", served " + attraction.getVisitorsServedCount()
                + ", cycles " + attraction.getCycleCount() + ".");
        int servedVisitors = attraction.runCycle();
        System.out.println("The cycle served " + servedVisitors + " visitor(s).");
        System.out.println("After the cycle: waiting " + attraction.getWaitingLineSize()
                + ", served " + attraction.getVisitorsServedCount()
                + ", cycles " + attraction.getCycleCount() + ".");
    }

    /**
     * Assigns a member of staff to a chosen attraction, or removes the operator who
     * is assigned now.
     */
    private void manageOperator() {
        Attraction attraction = chooseAttraction();
        if (attraction == null) {
            return;
        }
        System.out.println("The operator of " + attraction.getAttractionLabel() + " is "
                + (attraction.getOperator() == null
                        ? "none" : attraction.getOperator().getPersonName())
                + ".");
        int action = readInt("1 to assign an operator, 2 to remove the operator: ", 1, 2);
        if (action == 2) {
            attraction.removeOperator();
            return;
        }
        Staff staff = chooseStaff();
        if (staff != null) {
            attraction.assignOperator(staff);
        }
    }

    /**
     * Inspects a ride or the toilet with a chosen member of staff. The object is
     * closed while the inspection runs, so the console shows that the ride cannot
     * be used until the inspection has finished.
     */
    private void inspectSomething() {
        int kind = readInt("1 to inspect a ride, 2 to inspect the toilet: ", 1, 2);
        Inspectable item;
        if (kind == 1) {
            Ride ride = chooseRide();
            if (ride == null) {
                return;
            }
            item = ride;
        } else {
            item = northGateToilet;
        }
        Staff staff = chooseStaff();
        if (staff == null) {
            return;
        }
        String result = readText("Inspection result: ");
        System.out.println();
        if (staff.beginInspection(item)) {
            System.out.println("  open during the inspection: " + item.isOpen());
            staff.completeInspection(item, result);
            System.out.println("  open after the inspection: " + item.isOpen());
            System.out.println("  status: " + item.getInspectionStatus());
        }
    }

    /**
     * Shows the seats that each attraction has served, the number of different
     * visitors across the park, and the park-wide tally.
     */
    private void showStatistics() {
        System.out.println();
        park.printAttractionReport();
        park.countDistinctVisitors();
        System.out.println("  " + park.formatVisitorsServedAcrossPark());
    }

    /**
     * Saves the park to a file. A blank file name uses the default file name.
     */
    private void savePark() {
        String fileName = readLine("File name (blank for " + DEFAULT_BACKUP_FILE + "): ");
        if (fileName.isEmpty()) {
            fileName = DEFAULT_BACKUP_FILE;
        }
        ParkFileStore.savePark(park, fileName);
    }

    /**
     * Restores the park from a file. A missing or partly broken file is reported by
     * the reader; when nothing could be restored, the console keeps the park it
     * already has.
     */
    private void restorePark() {
        String fileName = readLine("File name (blank for " + DEFAULT_BACKUP_FILE + "): ");
        if (fileName.isEmpty()) {
            fileName = DEFAULT_BACKUP_FILE;
        }
        ParkRestoreResult result = ParkFileStore.loadPark(fileName);
        if (result.wasFileRead() && result.getAttractionsRestored() > 0) {
            park = result.getRestoredPark();
            System.out.println("The console now works with the restored park.");
        } else {
            System.out.println("Nothing was restored, so the console keeps the current park.");
        }
    }

    /**
     * Reads one attraction from the keyboard by its place in the list.
     *
     * @return the chosen attraction, or null when the park has no attractions
     */
    private Attraction chooseAttraction() {
        List<Attraction> attractions = park.getAttractions();
        if (attractions.isEmpty()) {
            System.out.println("The park has no attractions.");
            return null;
        }
        for (int index = 0; index < attractions.size(); index++) {
            System.out.println("  " + (index + 1) + ". " + attractions.get(index).getAttractionLabel());
        }
        int choice = readInt("Choose an attraction: ", 1, attractions.size());
        return attractions.get(choice - 1);
    }

    /**
     * Reads one ride from the keyboard by its place among the rides of the park.
     *
     * @return the chosen ride, or null when the park has no rides
     */
    private Ride chooseRide() {
        List<Ride> rides = new ArrayList<>();
        for (Attraction attraction : park.getAttractions()) {
            if (attraction instanceof Ride) {
                rides.add((Ride) attraction);
            }
        }
        if (rides.isEmpty()) {
            System.out.println("The park has no rides to inspect.");
            return null;
        }
        for (int index = 0; index < rides.size(); index++) {
            System.out.println("  " + (index + 1) + ". " + rides.get(index).getAttractionLabel());
        }
        int choice = readInt("Choose a ride: ", 1, rides.size());
        return rides.get(choice - 1);
    }

    /**
     * Reads one member of staff from the keyboard by the place in the short list.
     *
     * @return the chosen staff member
     */
    private Staff chooseStaff() {
        System.out.println("  1. " + danaLee);
        System.out.println("  2. " + omarHaddad);
        System.out.println("  3. " + graceKim);
        int choice = readInt("Choose a member of staff: ", 1, 3);
        if (choice == 1) {
            return danaLee;
        }
        if (choice == 2) {
            return omarHaddad;
        }
        return graceKim;
    }

    /**
     * Reads one line of text and trims it. When the input has ended, a
     * {@link ConsoleClosedException} is thrown so the menu can close itself.
     *
     * @param prompt the text that is printed before the input
     * @return the line that the user typed, without spaces around it
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (consoleScanner.hasNextLine() == false) {
            throw new ConsoleClosedException();
        }
        return consoleScanner.nextLine().trim();
    }

    /**
     * Reads a line that must not be empty, and asks again when it is empty.
     *
     * @param prompt the text that is printed before the input
     * @return the line that the user typed, which is never empty
     */
    private String readText(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() == false) {
                return text;
            }
            System.out.println("This value is required.");
        }
    }

    /**
     * Reads a whole number inside a range, and asks again when the input is not a
     * number or is outside the range.
     *
     * @param prompt the text that is printed before the input
     * @param minimum the smallest accepted number
     * @param maximum the largest accepted number
     * @return the number that the user typed
     */
    private int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value < minimum || value > maximum) {
                    System.out.println("Please enter a number from " + minimum + " to " + maximum + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * This exception is thrown when the input stream ends, so the menu can stop
     * instead of failing.
     */
    private static final class ConsoleClosedException extends RuntimeException {

        private static final long serialVersionUID = 1L; // a fixed identifier for this exception class
    }
}
