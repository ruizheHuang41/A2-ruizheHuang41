/**
 * This class represents one member of staff. A staff member is a person with a
 * role in the park, such as "Ride Operator" or "Safety Inspector". Staff members
 * operate the attractions, and they also carry out the safety inspections.
 *
 * <p>The inspection methods are written against the {@link Inspectable}
 * interface, not against a ride or a toilet, so the same staff object can inspect
 * any object that honours that contract, even when the objects share no common
 * ancestor.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class Staff extends Person {

    private final String staffRole; // the role of the staff member in the park

    /**
     * Creates a staff member with a chosen role.
     *
     * @param staffIdentifier the identifier of the staff member, which must store digits only
     * @param staffName the full name of the staff member
     * @param staffAge the age of the staff member in whole years
     * @param staffRole the role of the staff member in the park
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Staff(String staffIdentifier, String staffName, int staffAge, String staffRole) {
        super(staffIdentifier, staffName, staffAge);
        this.staffRole = checkRole(staffRole);
    }

    /**
     * Returns the role of this staff member.
     *
     * @return the role of this staff member
     */
    public String getStaffRole() {
        return staffRole;
    }

    /**
     * Starts an inspection of one inspectable item. The item decides whether the
     * inspection may start, because it knows whether it is already being
     * inspected; the staff member only asks for the inspection and passes itself
     * as the inspector.
     *
     * @param itemToInspect the ride, toilet or other inspectable item
     * @return true when the inspection started, otherwise false
     * @throws IllegalArgumentException when no item is supplied
     */
    public boolean beginInspection(Inspectable itemToInspect) {
        if (itemToInspect == null) {
            throw new IllegalArgumentException("An inspection needs an inspectable item.");
        }
        return itemToInspect.startInspection(this);
    }

    /**
     * Records the result of an inspection that is already underway and then
     * finishes the inspection, which lets the item reopen itself.
     *
     * @param itemToInspect the item that is being inspected
     * @param inspectionResult the result that should be recorded, for example "Passed"
     * @throws IllegalArgumentException when no item or no result is supplied
     */
    public void completeInspection(Inspectable itemToInspect, String inspectionResult) {
        if (itemToInspect == null) {
            throw new IllegalArgumentException("An inspection needs an inspectable item.");
        }
        itemToInspect.recordInspectionResult(inspectionResult);
        itemToInspect.finishInspection();
    }

    /**
     * Inspects one item from start to finish and records the result. This is the
     * convenient one-step method that the main method uses; it works on a ride and
     * on a toilet without knowing which one it was given.
     *
     * @param itemToInspect the item that should be inspected
     * @param inspectionResult the result that should be recorded
     * @throws IllegalArgumentException when no item or no result is supplied
     */
    public void performInspection(Inspectable itemToInspect, String inspectionResult) {
        if (beginInspection(itemToInspect)) {
            completeInspection(itemToInspect, inspectionResult);
        }
    }

    /**
     * Inspects one item and records the default result. This second version is
     * useful for a quick routine check when the caller has no special result to
     * report.
     *
     * @param itemToInspect the item that should be inspected
     */
    public void performInspection(Inspectable itemToInspect) {
        performInspection(itemToInspect, "Passed the routine safety check");
    }

    /**
     * Builds all of the details of this staff member in a readable form.
     *
     * @return the details of this staff member
     */
    @Override
    public String toString() {
        return "Staff: " + super.toString() + ", role: " + staffRole;
    }

    /**
     * Checks a staff role and returns it without spaces around it.
     *
     * @param roleToCheck the role that should be checked
     * @return the role without spaces around it
     * @throws IllegalArgumentException when the role is null or empty
     */
    private static String checkRole(String roleToCheck) {
        if (roleToCheck == null || roleToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff role is required.");
        }
        return roleToCheck.trim();
    }
}
