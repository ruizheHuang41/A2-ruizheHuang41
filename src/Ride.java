/**
 * This class represents a ride, such as a roller coaster or a merry-go-round. A
 * ride is an attraction, so it inherits the waiting line, the visit history, the
 * operator and the shared cycle machinery. A ride is also something that staff
 * must inspect for technical reasons, so it implements {@link Inspectable}.
 *
 * <p>A ride only runs when somebody is waiting, and it must refuse to run while
 * it is closed for an inspection. The inspection contract and the running rule
 * are both supplied here, while the cycle itself is inherited from
 * {@link Attraction#runCycle()}.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    private boolean rideIsOpen; // true when the ride may be used by visitors

    private boolean inspectionInProgress; // true while a member of staff is inspecting the ride

    private String lastInspectionResult; // the result of the most recent inspection, empty when there is none

    private String lastInspectorName; // the name of the staff member who inspected the ride most recently

    /**
     * Creates a ride with all of its details. A new ride is open and has not been
     * inspected yet.
     *
     * @param rideIdentifier the identifier of the ride, which must store digits only
     * @param rideName the name of the ride
     * @param visitorsPerCycle the greatest number of visitors that one cycle may serve
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Ride(String rideIdentifier, String rideName, int visitorsPerCycle) {
        super(rideIdentifier, rideName, visitorsPerCycle);
        this.rideIsOpen = true;
        this.inspectionInProgress = false;
        this.lastInspectionResult = "";
        this.lastInspectorName = "";
    }

    /**
     * Answers whether this ride may run a cycle right now. A ride refuses when it
     * is closed for an inspection, and it also refuses when nobody is waiting,
     * because a ride does nothing with an empty line.
     *
     * @return null when a cycle may run, or a short reason when it may not
     */
    @Override
    protected String checkCycleAllowed() {
        if (rideIsOpen == false) {
            return "the ride is closed for inspection";
        }
        if (getWaitingLineSize() == 0) {
            return "nobody is waiting in the line";
        }
        return null;
    }

    /**
     * Returns the kind of this attraction.
     *
     * @return the text "Ride"
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * Starts an inspection and closes the ride while the inspection is underway,
     * so no visitor can be served until the inspection has finished.
     *
     * @param inspector the member of staff who carries out the inspection
     * @return true when the inspection started, or false when another inspection is already underway
     * @throws IllegalArgumentException when no inspector is supplied
     */
    @Override
    public boolean startInspection(Staff inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs a member of staff.");
        }
        if (inspectionInProgress) {
            System.out.println("[" + getAttractionLabel()
                    + "] cannot start another inspection: one is already underway with "
                    + lastInspectorName + ".");
            return false;
        }
        inspectionInProgress = true;
        rideIsOpen = false;
        lastInspectorName = inspector.getPersonName();
        System.out.println("[" + getAttractionLabel() + "] is now closed for inspection by "
                + lastInspectorName + " (ID " + inspector.getPersonIdentifier() + ").");
        return true;
    }

    /**
     * Records the result of the inspection that is underway.
     *
     * @param inspectionResult the result that should be recorded
     * @throws IllegalArgumentException when no result is supplied
     */
    @Override
    public void recordInspectionResult(String inspectionResult) {
        if (inspectionResult == null || inspectionResult.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection result is required.");
        }
        if (inspectionInProgress == false) {
            System.out.println("[" + getAttractionLabel()
                    + "] cannot record a result because no inspection is underway.");
            return;
        }
        lastInspectionResult = inspectionResult.trim();
        System.out.println("[" + getAttractionLabel() + "] recorded the inspection result: \""
                + lastInspectionResult + "\".");
    }

    /**
     * Finishes the inspection and reopens the ride, so it can serve visitors
     * again.
     */
    @Override
    public void finishInspection() {
        if (inspectionInProgress == false) {
            System.out.println("[" + getAttractionLabel() + "] has no inspection to finish.");
            return;
        }
        inspectionInProgress = false;
        rideIsOpen = true;
        System.out.println("[" + getAttractionLabel()
                + "] inspection finished and the ride is open again. Result: \""
                + lastInspectionResult + "\".");
    }

    /**
     * Reports whether the ride is open and may be used.
     *
     * @return true when the ride is open
     */
    @Override
    public boolean isOpen() {
        return rideIsOpen;
    }

    /**
     * Reports the current inspection status of the ride.
     *
     * @return a sentence that describes the inspection status
     */
    @Override
    public String getInspectionStatus() {
        if (inspectionInProgress) {
            return "Inspection in progress by " + lastInspectorName;
        }
        if (lastInspectionResult.isEmpty()) {
            return "No inspection has been recorded today";
        }
        return "Last inspection by " + lastInspectorName + ": " + lastInspectionResult;
    }

    /**
     * Returns a short name that identifies this ride in an inspection message.
     *
     * @return the type, the identifier and the name of this ride
     */
    @Override
    public String getInspectableName() {
        return getAttractionLabel();
    }

    /**
     * Returns the result of the most recent inspection.
     *
     * @return the result of the most recent inspection, or an empty text when there is none
     */
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    /**
     * Builds all of the details of this ride in a readable form.
     *
     * @return the details of this ride
     */
    @Override
    public String toString() {
        return super.toString() + "\n  ride status: " + (rideIsOpen ? "open" : "closed for inspection")
                + "\n  inspection status: " + getInspectionStatus();
    }
}
