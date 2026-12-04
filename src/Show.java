/**
 * This class represents a show, such as a live performance on a stage. A show is
 * an attraction, so it shares the waiting line, the visit history, the operator
 * and the cycle machinery with a ride.
 *
 * <p>A show differs from a ride in exactly one rule: a performance goes ahead even
 * when nobody is waiting, because the performers are already on the stage. A show
 * is therefore not inspectable, and it does not implement {@link Inspectable};
 * only its own running rule is supplied here.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class Show extends Attraction {

    private final int showDurationMinutes; // the length of one performance in minutes

    /**
     * Creates a show with all of its details.
     *
     * @param showIdentifier the identifier of the show, which must store digits only
     * @param showName the name of the show
     * @param visitorsPerCycle the greatest number of visitors that one performance may admit
     * @param showDurationMinutes the length of one performance in minutes
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Show(String showIdentifier, String showName, int visitorsPerCycle, int showDurationMinutes) {
        super(showIdentifier, showName, visitorsPerCycle);
        if (showDurationMinutes < 1) {
            throw new IllegalArgumentException("A show must last at least one minute.");
        }
        this.showDurationMinutes = showDurationMinutes;
    }

    /**
     * Answers whether this show may run a cycle right now. A show always runs when
     * an operator is assigned, even when the line is empty, so this method never
     * refuses; the operator check is already done by {@link Attraction#runCycle()}.
     *
     * @return null, which means that the performance may always go ahead
     */
    @Override
    protected String checkCycleAllowed() {
        return null;
    }

    /**
     * Returns the kind of this attraction.
     *
     * @return the text "Show"
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * Returns the length of one performance.
     *
     * @return the length of one performance in minutes
     */
    public int getShowDurationMinutes() {
        return showDurationMinutes;
    }

    /**
     * Builds all of the details of this show in a readable form.
     *
     * @return the details of this show
     */
    @Override
    public String toString() {
        return super.toString() + "\n  show duration: " + showDurationMinutes + " minutes";
    }
}
