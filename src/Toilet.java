/**
 * This class represents a toilet in the park. A toilet is a facility, not an
 * attraction, so it does not extend {@link Attraction} and it has no waiting line,
 * no visit history and no cycles. It is something that staff must inspect, just
 * like a ride, so it implements {@link Inspectable}.
 *
 * <p>This class is the reason the inspection behaviour is an interface rather than
 * a superclass: a ride and a toilet share no ancestor, but a member of staff must
 * be able to inspect both of them through one method.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class Toilet implements Inspectable {

    private final String toiletIdentifier; // the identifier of the toilet, which stores digits only

    private final String toiletLocation; // where the toilet is in the park, for example "North Gate"

    private boolean toiletIsOpen; // true when visitors may use the toilet

    private boolean inspectionInProgress; // true while a member of staff is inspecting the toilet

    private String lastInspectionResult; // the result of the most recent inspection, empty when there is none

    private String lastInspectorName; // the name of the staff member who inspected the toilet most recently

    /**
     * Creates a toilet with all of its details. A new toilet is open and has not
     * been inspected yet.
     *
     * @param toiletIdentifier the identifier of the toilet, which must store digits only
     * @param toiletLocation the place in the park where the toilet stands
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Toilet(String toiletIdentifier, String toiletLocation) {
        this.toiletIdentifier = checkToiletIdentifier(toiletIdentifier);
        this.toiletLocation = Person.checkName(toiletLocation);
        this.toiletIsOpen = true;
        this.inspectionInProgress = false;
        this.lastInspectionResult = "";
        this.lastInspectorName = "";
    }

    /**
     * Starts an inspection and closes the toilet while the inspection is underway,
     * so visitors cannot use it until the inspection has finished.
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
            System.out.println("[" + getInspectableName()
                    + "] cannot start another inspection: one is already underway with "
                    + lastInspectorName + ".");
            return false;
        }
        inspectionInProgress = true;
        toiletIsOpen = false;
        lastInspectorName = inspector.getPersonName();
        System.out.println("[" + getInspectableName() + "] is now closed for inspection by "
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
            System.out.println("[" + getInspectableName()
                    + "] cannot record a result because no inspection is underway.");
            return;
        }
        lastInspectionResult = inspectionResult.trim();
        System.out.println("[" + getInspectableName() + "] recorded the inspection result: \""
                + lastInspectionResult + "\".");
    }

    /**
     * Finishes the inspection and reopens the toilet, so visitors can use it
     * again.
     */
    @Override
    public void finishInspection() {
        if (inspectionInProgress == false) {
            System.out.println("[" + getInspectableName() + "] has no inspection to finish.");
            return;
        }
        inspectionInProgress = false;
        toiletIsOpen = true;
        System.out.println("[" + getInspectableName()
                + "] inspection finished and the toilet is open again. Result: \""
                + lastInspectionResult + "\".");
    }

    /**
     * Reports whether the toilet is open and may be used.
     *
     * @return true when the toilet is open
     */
    @Override
    public boolean isOpen() {
        return toiletIsOpen;
    }

    /**
     * Reports the current inspection status of the toilet.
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
     * Returns a short name that identifies this toilet in an inspection message.
     *
     * @return the identifier and the location of this toilet
     */
    @Override
    public String getInspectableName() {
        return "Toilet " + toiletIdentifier + " (" + toiletLocation + ")";
    }

    /**
     * Returns the identifier of this toilet.
     *
     * @return the identifier of this toilet
     */
    public String getToiletIdentifier() {
        return toiletIdentifier;
    }

    /**
     * Returns the place in the park where this toilet stands.
     *
     * @return the location of this toilet
     */
    public String getToiletLocation() {
        return toiletLocation;
    }

    /**
     * Builds all of the details of this toilet in a readable form.
     *
     * @return the details of this toilet
     */
    @Override
    public String toString() {
        return getInspectableName() + " - " + (toiletIsOpen ? "open" : "closed for inspection")
                + ", inspection status: " + getInspectionStatus();
    }

    /**
     * Checks a toilet identifier and returns it unchanged when it is acceptable.
     * A toilet identifier stores digits only, so the park can print it and keep it
     * apart from the attractions without ambiguity.
     *
     * @param identifierToCheck the identifier that should be checked
     * @return the same identifier when it is acceptable
     * @throws IllegalArgumentException when the identifier is null, empty or not made of digits
     */
    private static String checkToiletIdentifier(String identifierToCheck) {
        if (identifierToCheck == null || identifierToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("A toilet identifier is required.");
        }
        String trimmedIdentifier = identifierToCheck.trim(); // the identifier without spaces around it
        for (int index = 0; index < trimmedIdentifier.length(); index++) {
            if (Character.isDigit(trimmedIdentifier.charAt(index)) == false) {
                throw new IllegalArgumentException(
                        "The toilet identifier \"" + trimmedIdentifier + "\" must store digits only.");
            }
        }
        return trimmedIdentifier;
    }
}
