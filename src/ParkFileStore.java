import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * This class saves the park to a text file and reads it back again. One file holds
 * the whole park. Every line is one record, and the values of a record are
 * separated by commas:
 *
 * <pre>
 * ATTRACTION,kind,id,name,visitorsPerCycle,cycleCount,operatorId,operatorName,operatorAge,operatorRole,extra
 * QUEUE,attractionId,visitorId,visitorName,visitorAge,ticketType
 * HISTORY,attractionId,visitorId,visitorName,visitorAge,ticketType
 * </pre>
 *
 * <p>The file is written attraction by attraction, so the queue and history lines
 * of an attraction always follow its ATTRACTION line. A missing file, an
 * unreadable file or a malformed line never crashes the program: the reader
 * reports the problem, skips the bad line and carries on, and it returns a
 * {@link ParkRestoreResult} that says how much was restored and how many lines were
 * skipped. Every stream is opened in a try-with-resources statement, so the file is
 * closed whatever happens.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class ParkFileStore {

    private static final String VALUE_SEPARATOR = ","; // the delimiter between the values of one record

    private static final String ATTRACTION_RECORD = "ATTRACTION"; // the first value of an attraction record

    private static final String QUEUE_RECORD = "QUEUE"; // the first value of a waiting-line record

    private static final String HISTORY_RECORD = "HISTORY"; // the first value of a visit-history record

    private static final String RIDE_KIND = "RIDE"; // the kind value that rebuilds a Ride

    private static final String SHOW_KIND = "SHOW"; // the kind value that rebuilds a Show

    private static final String NO_EXTRA_VALUE = "-"; // the extra value of an attraction that has none

    private static final int ATTRACTION_VALUE_COUNT = 11; // the number of values in one ATTRACTION record

    private static final int VISITOR_VALUE_COUNT = 6; // the number of values in one QUEUE or HISTORY record

    /**
     * Saves every attraction of the park to one text file, including the operator
     * of each attraction, the visitors who are still waiting, and the visitors in
     * each visit history.
     *
     * @param park the park that should be saved
     * @param fileName the name of the file that should be written
     * @return true when the file was written, otherwise false
     * @throws IllegalArgumentException when no park or no file name is supplied
     */
    public static boolean savePark(ThemePark park, String fileName) {
        if (park == null) {
            throw new IllegalArgumentException("A park is required to save.");
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("A file name is required to save the park.");
        }
        int queueVisitorsSaved = 0; // the number of waiting visitors that were written
        int historyVisitorsSaved = 0; // the number of served visitors that were written
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(fileName.trim()))) {
            for (Attraction attraction : park.getAttractions()) {
                writer.write(buildAttractionRecord(attraction));
                writer.newLine();
                for (Visitor waitingVisitor : attraction.getWaitingVisitors()) {
                    writer.write(buildVisitorRecord(QUEUE_RECORD, attraction.getAttractionIdentifier(), waitingVisitor));
                    writer.newLine();
                    queueVisitorsSaved++;
                }
                for (Visitor servedVisitor : attraction.getVisitHistory()) {
                    writer.write(buildVisitorRecord(HISTORY_RECORD, attraction.getAttractionIdentifier(), servedVisitor));
                    writer.newLine();
                    historyVisitorsSaved++;
                }
            }
            System.out.println("[Backup] saved " + park.getAttractionCount() + " attraction(s), "
                    + queueVisitorsSaved + " waiting visitor(s) and " + historyVisitorsSaved
                    + " history visitor(s) to \"" + fileName.trim() + "\".");
            return true;
        } catch (IOException | InvalidPathException exception) {
            System.out.println("[Backup] could not save the park to \"" + fileName.trim() + "\": "
                    + exception.getMessage() + ".");
            return false;
        }
    }

    /**
     * Reads a park back from a text file. A missing file, an unreadable file and a
     * malformed line are all reported instead of being allowed to crash the
     * program, and one bad line never costs the rest of the park's data.
     *
     * @param fileName the name of the file that should be read
     * @return the result of the restore, which always holds a park, even when the file could not be read
     * @throws IllegalArgumentException when no file name is supplied
     */
    public static ParkRestoreResult loadPark(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("A file name is required to load the park.");
        }
        String trimmedFileName = fileName.trim();
        ThemePark restoredPark = new ThemePark(); // the park that will be rebuilt
        Path filePath;
        try {
            filePath = Paths.get(trimmedFileName);
        } catch (InvalidPathException exception) {
            System.out.println("[Backup] the file name \"" + trimmedFileName + "\" is not a valid path: "
                    + exception.getMessage() + ".");
            return new ParkRestoreResult(restoredPark, 0, 0, 0, false,
                    "The file name is not a valid path.");
        }
        if (Files.exists(filePath) == false) {
            System.out.println("[Backup] the file \"" + trimmedFileName
                    + "\" does not exist, so there is nothing to restore.");
            return new ParkRestoreResult(restoredPark, 0, 0, 0, false,
                    "The backup file does not exist.");
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (IOException exception) {
            System.out.println("[Backup] the file \"" + trimmedFileName + "\" could not be read: "
                    + exception.getMessage() + ".");
            return new ParkRestoreResult(restoredPark, 0, 0, 0, false,
                    "The backup file could not be read.");
        }
        int attractionsRestored = 0; // the number of attractions that were rebuilt
        int visitorsRestored = 0; // the number of queue and history visitors that were rebuilt
        int linesSkipped = 0; // the number of lines that could not be read
        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            String currentLine = lines.get(lineIndex).trim(); // the line without spaces around it
            if (currentLine.isEmpty()) {
                continue;
            }
            String[] values = currentLine.split(VALUE_SEPARATOR, -1); // every value, including empty ones
            try {
                if (ATTRACTION_RECORD.equals(values[0])) {
                    Attraction restoredAttraction = buildAttraction(values); // the attraction described by this line
                    if (restoredPark.registerAttraction(restoredAttraction)) {
                        attractionsRestored++;
                    } else {
                        throw new IllegalArgumentException(
                                "the identifier " + values[2] + " is already used by another attraction");
                    }
                } else if (QUEUE_RECORD.equals(values[0]) || HISTORY_RECORD.equals(values[0])) {
                    Attraction attraction = requireAttraction(restoredPark, values); // the attraction that owns this visitor
                    Visitor visitor = buildVisitor(values); // the visitor described by this line
                    if (QUEUE_RECORD.equals(values[0])) {
                        attraction.addVisitorToLine(visitor);
                    } else {
                        attraction.recordVisit(visitor);
                    }
                    visitorsRestored++;
                } else {
                    throw new IllegalArgumentException("unknown record type \"" + values[0] + "\"");
                }
            } catch (IllegalArgumentException | IndexOutOfBoundsException exception) {
                linesSkipped++;
                System.out.println("[Backup] line " + (lineIndex + 1) + " was skipped: "
                        + exception.getMessage() + " (the line was \"" + currentLine + "\").");
            }
        }
        String summary = "Restored " + attractionsRestored + " attraction(s) and " + visitorsRestored
                + " queue or history visitor(s); skipped " + linesSkipped + " line(s).";
        System.out.println("[Backup] " + summary);
        return new ParkRestoreResult(restoredPark, attractionsRestored, visitorsRestored,
                linesSkipped, true, summary);
    }

    /**
     * Builds the text of one ATTRACTION record from an attraction.
     *
     * @param attraction the attraction that should be written
     * @return one line of text without a line break
     */
    private static String buildAttractionRecord(Attraction attraction) {
        Staff operator = attraction.getOperator(); // the operator of the attraction, or null when nobody is assigned
        String kind = attraction instanceof Show ? SHOW_KIND : RIDE_KIND; // the kind that the reader must rebuild
        String extra = attraction instanceof Show
                ? String.valueOf(((Show) attraction).getShowDurationMinutes())
                : NO_EXTRA_VALUE; // the extra value that only a show needs
        String operatorIdentifier = operator == null ? "" : operator.getPersonIdentifier(); // the operator identifier, or empty
        String operatorName = operator == null ? "" : operator.getPersonName(); // the operator name, or empty
        String operatorAge = operator == null ? "" : String.valueOf(operator.getPersonAge()); // the operator age, or empty
        String operatorRole = operator == null ? "" : operator.getStaffRole(); // the operator role, or empty
        return ATTRACTION_RECORD + VALUE_SEPARATOR + kind + VALUE_SEPARATOR
                + attraction.getAttractionIdentifier() + VALUE_SEPARATOR
                + attraction.getAttractionName() + VALUE_SEPARATOR
                + attraction.getVisitorsPerCycle() + VALUE_SEPARATOR
                + attraction.getCycleCount() + VALUE_SEPARATOR
                + operatorIdentifier + VALUE_SEPARATOR
                + operatorName + VALUE_SEPARATOR
                + operatorAge + VALUE_SEPARATOR
                + operatorRole + VALUE_SEPARATOR
                + extra;
    }

    /**
     * Builds the text of one QUEUE or HISTORY record from a visitor.
     *
     * @param recordType the record type that should start the line
     * @param attractionIdentifier the identifier of the attraction that owns the visitor
     * @param visitor the visitor that should be written
     * @return one line of text without a line break
     */
    private static String buildVisitorRecord(String recordType, String attractionIdentifier, Visitor visitor) {
        return recordType + VALUE_SEPARATOR + attractionIdentifier + VALUE_SEPARATOR
                + visitor.getPersonIdentifier() + VALUE_SEPARATOR
                + visitor.getPersonName() + VALUE_SEPARATOR
                + visitor.getPersonAge() + VALUE_SEPARATOR
                + visitor.getVisitorTicketType();
    }

    /**
     * Rebuilds one attraction from the values of an ATTRACTION record.
     *
     * @param values the values of the record
     * @return the attraction that the record describes
     * @throws IllegalArgumentException when the record is not in the expected format
     */
    private static Attraction buildAttraction(String[] values) {
        if (values.length != ATTRACTION_VALUE_COUNT) {
            throw new IllegalArgumentException("an ATTRACTION record needs " + ATTRACTION_VALUE_COUNT
                    + " values but the line had " + values.length);
        }
        String kind = values[1]; // the kind of attraction
        String identifier = values[2]; // the identifier of the attraction
        String name = values[3]; // the name of the attraction
        int visitorsPerCycle = parseInteger(values[4], "visitors per cycle"); // the batch size of one cycle
        int cycleCount = parseInteger(values[5], "cycle count"); // the number of cycles that had already run
        Attraction attraction;
        if (RIDE_KIND.equals(kind)) {
            attraction = new Ride(identifier, name, visitorsPerCycle);
        } else if (SHOW_KIND.equals(kind)) {
            int duration = parseInteger(values[10], "show duration"); // the length of one performance
            attraction = new Show(identifier, name, visitorsPerCycle, duration);
        } else {
            throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
        }
        if (values[6].isEmpty() == false) {
            int operatorAge = parseInteger(values[8], "operator age"); // the age of the saved operator
            Staff operator = new Staff(values[6], values[7], operatorAge, values[9]); // the operator that is rebuilt
            attraction.assignOperator(operator);
        }
        attraction.restoreCycleCount(cycleCount);
        return attraction;
    }

    /**
     * Finds the attraction that owns a QUEUE or HISTORY record.
     *
     * @param park the park that is being rebuilt
     * @param values the values of the record
     * @return the attraction that the record belongs to
     * @throws IllegalArgumentException when the record is malformed or its attraction has not been read yet
     */
    private static Attraction requireAttraction(ThemePark park, String[] values) {
        if (values.length != VISITOR_VALUE_COUNT) {
            throw new IllegalArgumentException("a " + values[0] + " record needs " + VISITOR_VALUE_COUNT
                    + " values but the line had " + values.length);
        }
        Attraction attraction = park.findAttraction(values[1]); // the attraction that the record belongs to
        if (attraction == null) {
            throw new IllegalArgumentException("the attraction " + values[1] + " has not been read yet");
        }
        return attraction;
    }

    /**
     * Rebuilds one visitor from the values of a QUEUE or HISTORY record.
     *
     * @param values the values of the record
     * @return the visitor that the record describes
     * @throws IllegalArgumentException when the record is not in the expected format
     */
    private static Visitor buildVisitor(String[] values) {
        int age = parseInteger(values[4], "visitor age"); // the age of the saved visitor
        return new Visitor(values[2], values[3], age, values[5]);
    }

    /**
     * Reads one whole number and explains which field was wrong when it fails.
     *
     * @param text the text that should be read
     * @param fieldName the name of the field, used in the message
     * @return the number that the text describes
     * @throws IllegalArgumentException when the text is not a whole number
     */
    private static int parseInteger(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("the " + fieldName + " \"" + text + "\" is not a whole number");
        }
    }
}
