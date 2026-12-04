/**
 * This interface is the shared contract for everything in the park that a member
 * of staff can inspect, whatever kind of thing it is. A ride is an attraction and
 * a toilet is a facility, so the two classes share no common ancestor; the
 * interface is what allows one staff method to work with both of them.
 *
 * <p>The contract only contains what every inspectable item must be able to do:
 * start an inspection, record its result, finish the inspection and reopen,
 * report whether the item is currently open, and report its current status. It
 * deliberately contains nothing about waiting lines, serving visitors or running
 * cycles, because a toilet must honour the same contract as a ride and has no
 * such behaviour.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Starts an inspection and closes the item while the inspection is underway.
     * The item itself decides whether a new inspection may start, because only the
     * item knows whether another inspection is already running.
     *
     * @param inspector the member of staff who carries out the inspection
     * @return true when the inspection started, or false when it could not start
     * @throws IllegalArgumentException when no inspector is supplied
     */
    boolean startInspection(Staff inspector);

    /**
     * Records the result of the inspection that is currently underway.
     *
     * @param inspectionResult the result that should be recorded
     * @throws IllegalArgumentException when no result is supplied
     */
    void recordInspectionResult(String inspectionResult);

    /**
     * Finishes the inspection and reopens the item, so it can be used again.
     */
    void finishInspection();

    /**
     * Reports whether the item is currently open and may be used.
     *
     * @return true when the item is open, otherwise false
     */
    boolean isOpen();

    /**
     * Reports the current inspection status in a readable sentence.
     *
     * @return the current inspection status
     */
    String getInspectionStatus();

    /**
     * Returns a short name that identifies the item in a message, for example
     * "Ride 201 (Thunder Run)" or "Toilet 401 (North Gate)".
     *
     * @return a short name that identifies the inspectable item
     */
    String getInspectableName();
}
