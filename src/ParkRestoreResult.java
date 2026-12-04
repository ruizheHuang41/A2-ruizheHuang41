/**
 * This class holds the outcome of one attempt to read a saved park back from a
 * file. A reader needs more than the park itself: it also needs to know whether
 * the file could be read at all, how many attractions and visitors were restored,
 * and how many lines had to be skipped because they were not in the expected
 * format.
 *
 * <p>Returning a result object instead of throwing an exception keeps the failure
 * information together with the partial park, so a single bad line does not cost
 * the rest of the park's data.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class ParkRestoreResult {

    private final ThemePark restoredPark; // the park that was rebuilt, which may be partly or completely empty

    private final int attractionsRestored; // the number of attractions that were rebuilt

    private final int visitorsRestored; // the number of queue and history visitors that were rebuilt

    private final int linesSkipped; // the number of lines that could not be read

    private final boolean fileWasRead; // true when the file existed and could be opened

    private final String message; // a readable summary of what happened

    /**
     * Creates the result of one restore attempt.
     *
     * @param restoredPark the park that was rebuilt
     * @param attractionsRestored the number of attractions that were rebuilt
     * @param visitorsRestored the number of queue and history visitors that were rebuilt
     * @param linesSkipped the number of lines that could not be read
     * @param fileWasRead true when the file existed and could be opened
     * @param message a readable summary of what happened
     */
    public ParkRestoreResult(ThemePark restoredPark, int attractionsRestored, int visitorsRestored,
            int linesSkipped, boolean fileWasRead, String message) {
        this.restoredPark = restoredPark;
        this.attractionsRestored = attractionsRestored;
        this.visitorsRestored = visitorsRestored;
        this.linesSkipped = linesSkipped;
        this.fileWasRead = fileWasRead;
        this.message = message;
    }

    /**
     * Returns the park that was rebuilt. It is never null, but it may be empty when
     * the file could not be read.
     *
     * @return the park that was rebuilt
     */
    public ThemePark getRestoredPark() {
        return restoredPark;
    }

    /**
     * Returns the number of attractions that were rebuilt.
     *
     * @return the number of attractions that were rebuilt
     */
    public int getAttractionsRestored() {
        return attractionsRestored;
    }

    /**
     * Returns the number of queue and history visitors that were rebuilt.
     *
     * @return the number of visitors that were rebuilt
     */
    public int getVisitorsRestored() {
        return visitorsRestored;
    }

    /**
     * Returns the number of lines that could not be read.
     *
     * @return the number of skipped lines
     */
    public int getLinesSkipped() {
        return linesSkipped;
    }

    /**
     * Reports whether the file existed and could be opened.
     *
     * @return true when the file was read
     */
    public boolean wasFileRead() {
        return fileWasRead;
    }

    /**
     * Returns a readable summary of what happened during the restore.
     *
     * @return the summary of the restore
     */
    public String getMessage() {
        return message;
    }

    /**
     * Builds the summary of the restore in a readable form.
     *
     * @return the summary of the restore
     */
    @Override
    public String toString() {
        return message;
    }
}
