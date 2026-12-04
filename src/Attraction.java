import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * This class stores everything that a ride and a show have in common: an
 * identifier, a name, the waiting line, the visit history, the operator, the
 * number of visitors that one cycle may serve, and the number of cycles that have
 * run today.
 *
 * <p>The class is abstract because the park only has concrete kinds of
 * attraction. Every attraction serves its visitors in cycles, and the shared
 * steps of a cycle live here in {@link #runCycle()} once. The two concrete kinds
 * only answer one question: may a cycle run right now? A ride answers "only when
 * somebody is waiting and I am open", a show answers "always". That single
 * difference is supplied by {@link #checkCycleAllowed()}.</p>
 *
 * <p>The waiting line is a {@link Deque} built on an {@link ArrayDeque}, because
 * visitors are served strictly in the order in which they joined and the line has
 * no fixed limit. The visit history is an {@link ArrayList}, because it grows
 * without limit and the same visitor may legitimately appear in it more than
 * once.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public abstract class Attraction {

    private final String attractionIdentifier; // the identifier of the attraction, which stores digits only

    private final String attractionName; // the name of the attraction, for example "Thunder Run"

    private final int visitorsPerCycle; // the greatest number of visitors that one cycle may serve

    private final Deque<Visitor> waitingLine; // the visitors who are waiting, in the order in which they joined

    private final List<Visitor> visitHistory; // every visitor that has been served today, in the order of service

    private Staff attractionOperator; // the staff member who runs the attraction, or null when nobody is assigned

    private int cycleCount; // the number of cycles that have run today

    /**
     * Creates an attraction with all of the shared details. Only subclasses may
     * call this constructor, so no "generic attraction" can ever be created.
     *
     * @param attractionIdentifier the identifier of the attraction, which must store digits only
     * @param attractionName the name of the attraction
     * @param visitorsPerCycle the greatest number of visitors that one cycle may serve
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    protected Attraction(String attractionIdentifier, String attractionName, int visitorsPerCycle) {
        this.attractionIdentifier = checkAttractionIdentifier(attractionIdentifier);
        this.attractionName = Person.checkName(attractionName);
        if (visitorsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }
        this.visitorsPerCycle = visitorsPerCycle;
        this.waitingLine = new ArrayDeque<>();
        this.visitHistory = new ArrayList<>();
        this.attractionOperator = null;
        this.cycleCount = 0;
    }

    /**
     * Adds one visitor to the end of the waiting line. Visitors are served in the
     * order in which they joined, so the new visitor always joins at the back.
     *
     * @param visitor the visitor who joins the line
     * @throws IllegalArgumentException when no visitor is supplied
     */
    public void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to join the waiting line.");
        }
        waitingLine.addLast(visitor);
        System.out.println("[" + getAttractionLabel() + "] " + visitor.getPersonName() + " (ID "
                + visitor.getPersonIdentifier() + ") joined the waiting line at position " + waitingLine.size() + ".");
    }

    /**
     * Removes the visitor who should be served next, which is the visitor at the
     * front of the line, and reports who it was. When the line is empty this method
     * reports that nobody can be served and returns null instead of failing.
     *
     * @return the visitor at the front of the line, or null when the line is empty
     */
    public Visitor removeNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("[" + getAttractionLabel()
                    + "] nobody is waiting, so there is no next visitor to serve.");
            return null;
        }
        Visitor nextVisitor = waitingLine.removeFirst(); // the visitor who joined the line first
        System.out.println("[" + getAttractionLabel() + "] " + nextVisitor.getPersonName() + " (ID "
                + nextVisitor.getPersonIdentifier() + ") is next in line and has been taken out to be served.");
        return nextVisitor;
    }

    /**
     * Displays every waiting visitor in the order in which the visitors joined the
     * line, so the first visitor to be served is printed first.
     */
    public void displayWaitingLine() {
        System.out.println("[" + getAttractionLabel() + "] waiting line (" + waitingLine.size() + " visitor(s)):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (the waiting line is empty)");
            return;
        }
        int position = 1; // the place of the visitor in the line, starting at the front
        for (Visitor waitingVisitor : waitingLine) {
            System.out.println("  " + position + ". " + waitingVisitor);
            position++;
        }
    }

    /**
     * Records one visitor in the visit history, for example after the visitor has
     * been served. The same visitor may be recorded more than once, because a
     * visitor may come back and be served on another cycle.
     *
     * @param visitor the visitor who should be recorded
     * @throws IllegalArgumentException when no visitor is supplied
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to record a visit.");
        }
        visitHistory.add(visitor);
        System.out.println("[" + getAttractionLabel() + "] recorded " + visitor.getPersonName() + " (ID "
                + visitor.getPersonIdentifier() + ") in the visit history (total served today: "
                + visitHistory.size() + ").");
    }

    /**
     * Checks whether one visitor already appears in the visit history. The answer
     * comes from {@link Visitor#equals(Object)}, so two visitor objects that describe
     * the same person are recognised even when they are different objects.
     *
     * @param visitor the visitor who should be looked for
     * @return true when the visitor appears in the history
     * @throws IllegalArgumentException when no visitor is supplied
     */
    public boolean hasVisited(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to search the visit history.");
        }
        boolean visitorWasFound = visitHistory.contains(visitor); // true when the history holds the same person
        System.out.println("[" + getAttractionLabel() + "] has served " + visitor.getPersonName() + " (ID "
                + visitor.getPersonIdentifier() + "): " + visitorWasFound + ".");
        return visitorWasFound;
    }

    /**
     * Displays the whole visit history in the order in which the visitors were
     * served.
     */
    public void displayVisitHistory() {
        System.out.println("[" + getAttractionLabel() + "] visit history in the order served ("
                + visitHistory.size() + " visitor(s)):");
        displayVisitors(visitHistory);
    }

    /**
     * Displays the visit history ordered by the age of the visitors, youngest
     * first. The history itself is not reordered: the method sorts a copy, so the
     * order in which visitors were served is kept.
     */
    public void displayVisitHistoryByAge() {
        List<Visitor> historyByAge = new ArrayList<>(visitHistory); // a copy that may be sorted
        Collections.sort(historyByAge); // Visitor implements Comparable and compares the ages
        System.out.println("[" + getAttractionLabel() + "] visit history sorted by age, youngest first:");
        displayVisitors(historyByAge);
    }

    /**
     * Displays the visit history ordered by the name of the visitors and then by
     * their identifiers. The name is the first piece of information and the
     * identifier decides the order when two visitors have the same name. This
     * order is supplied by a separate comparator, so it is independent of the
     * age ordering in {@link Visitor#compareTo(Visitor)}.
     */
    public void displayVisitHistoryByName() {
        List<Visitor> historyByName = new ArrayList<>(visitHistory); // a copy that may be sorted
        Collections.sort(historyByName, new VisitorNameComparator()); // the second ordering of the same history
        System.out.println("[" + getAttractionLabel()
                + "] visit history sorted by name, then by identifier:");
        displayVisitors(historyByName);
    }

    /**
     * Runs one cycle of this attraction. The shared steps live here: check that an
     * operator is assigned, ask the concrete kind whether a cycle may run, take the
     * next visitors from the front of the line, move them into the history, count
     * the cycle and report what happened.
     *
     * <p>The method is final because every kind of attraction must run a cycle in
     * exactly this way; only the answer to {@link #checkCycleAllowed()} differs.</p>
     *
     * @return the number of visitors who were served in this cycle, which is 0 when
     *         the attraction refused to run or when a show performed to an empty house
     */
    public final int runCycle() {
        if (attractionOperator == null) {
            System.out.println("[" + getAttractionLabel()
                    + "] refused to run a cycle: no operator is assigned.");
            return 0;
        }
        String refusalReason = checkCycleAllowed(); // null means that this kind of attraction may run now
        if (refusalReason != null) {
            System.out.println("[" + getAttractionLabel() + "] refused to run a cycle: " + refusalReason + ".");
            return 0;
        }
        int seatsToServe = Math.min(visitorsPerCycle, waitingLine.size()); // never take more visitors than are waiting
        List<Visitor> visitorsServedThisCycle = new ArrayList<>(); // the visitors taken from the front of the line
        for (int index = 0; index < seatsToServe; index++) {
            visitorsServedThisCycle.add(waitingLine.removeFirst());
        }
        for (Visitor servedVisitor : visitorsServedThisCycle) {
            visitHistory.add(servedVisitor);
            System.out.println("[" + getAttractionLabel() + "] served " + servedVisitor.getPersonName() + " (ID "
                    + servedVisitor.getPersonIdentifier() + ").");
        }
        cycleCount++;
        if (visitorsServedThisCycle.isEmpty()) {
            System.out.println("[" + getAttractionLabel() + "] cycle " + cycleCount
                    + " ran to an empty house: 0 visitors served.");
        } else {
            System.out.println("[" + getAttractionLabel() + "] cycle " + cycleCount + " finished: "
                    + visitorsServedThisCycle.size() + " visitor(s) served, " + visitHistory.size()
                    + " served today in total.");
        }
        return visitorsServedThisCycle.size();
    }

    /**
     * Answers whether this kind of attraction may run a cycle right now. A ride
     * only runs when it is open and somebody is waiting; a show always runs, even
     * when nobody is waiting. The shared part of the check, the operator, is
     * already done by {@link #runCycle()}.
     *
     * @return null when a cycle may run, or a short reason when it may not
     */
    protected abstract String checkCycleAllowed();

    /**
     * Returns the kind of this attraction, for example "Ride" or "Show".
     *
     * @return the kind of this attraction
     */
    public abstract String getAttractionType();

    /**
     * Assigns the member of staff who operates this attraction, replacing any
     * operator who was assigned before.
     *
     * @param staff the staff member who will operate the attraction
     * @throws IllegalArgumentException when no staff member is supplied
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("An operator is required.");
        }
        attractionOperator = staff;
        System.out.println("[" + getAttractionLabel() + "] " + staff.getPersonName() + " (ID "
                + staff.getPersonIdentifier() + ", " + staff.getStaffRole() + ") is now the operator.");
    }

    /**
     * Removes the operator of this attraction. When nobody is assigned the method
     * reports that instead of failing.
     */
    public void removeOperator() {
        if (attractionOperator == null) {
            System.out.println("[" + getAttractionLabel() + "] there is no operator to remove.");
            return;
        }
        System.out.println("[" + getAttractionLabel() + "] " + attractionOperator.getPersonName()
                + " (ID " + attractionOperator.getPersonIdentifier() + ") is no longer the operator.");
        attractionOperator = null;
    }

    /**
     * Restores the number of cycles that had already run when the park was saved.
     * This method exists for the backup reader in {@link ParkFileStore}; normal
     * operation counts cycles through {@link #runCycle()}.
     *
     * @param savedCycleCount the number of cycles that the saved file recorded
     * @throws IllegalArgumentException when the number is negative
     */
    public void restoreCycleCount(int savedCycleCount) {
        if (savedCycleCount < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative.");
        }
        cycleCount = savedCycleCount;
        System.out.println("[" + getAttractionLabel() + "] restored the cycle count to " + cycleCount + ".");
    }

    /**
     * Returns the identifier of this attraction.
     *
     * @return the identifier of this attraction
     */
    public String getAttractionIdentifier() {
        return attractionIdentifier;
    }

    /**
     * Returns the name of this attraction.
     *
     * @return the name of this attraction
     */
    public String getAttractionName() {
        return attractionName;
    }

    /**
     * Returns the greatest number of visitors that one cycle may serve.
     *
     * @return the number of visitors that one cycle may serve
     */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * Returns the operator of this attraction, or null when nobody is assigned.
     *
     * @return the operator of this attraction
     */
    public Staff getOperator() {
        return attractionOperator;
    }

    /**
     * Returns the number of cycles that have run today.
     *
     * @return the number of cycles that have run today
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Returns the number of visitors who are waiting in the line.
     *
     * @return the number of waiting visitors
     */
    public int getWaitingLineSize() {
        return waitingLine.size();
    }

    /**
     * Returns the number of visitors that this attraction has served today.
     *
     * @return the number of visitors in the visit history
     */
    public int getVisitorsServedCount() {
        return visitHistory.size();
    }

    /**
     * Returns a copy of the waiting line, so outside code can read the waiting
     * visitors without being able to change the line itself.
     *
     * @return a copy of the waiting visitors, in the order in which they joined
     */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a copy of the visit history, so outside code can read the served
     * visitors without being able to change the history itself.
     *
     * @return a copy of the served visitors, in the order of service
     */
    public List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    /**
     * Returns a short label that identifies this attraction in a message.
     *
     * @return the type, the identifier and the name of this attraction
     */
    public String getAttractionLabel() {
        return getAttractionType() + " " + attractionIdentifier + " (" + attractionName + ")";
    }

    /**
     * Builds all of the details of this attraction in a readable form.
     *
     * @return the details of this attraction
     */
    @Override
    public String toString() {
        StringBuilder details = new StringBuilder(); // the text that describes this attraction
        details.append(getAttractionLabel());
        details.append("\n  visitors per cycle: ").append(visitorsPerCycle);
        details.append("\n  operator: ").append(attractionOperator == null
                ? "none" : attractionOperator.getPersonName() + " (ID " + attractionOperator.getPersonIdentifier() + ")");
        details.append("\n  waiting visitors: ").append(waitingLine.size());
        details.append("\n  visitors served today: ").append(visitHistory.size());
        details.append("\n  cycles run today: ").append(cycleCount);
        return details.toString();
    }

    /**
     * Displays a list of visitors, one per line, and reports when the list is
     * empty.
     *
     * @param visitorsToDisplay the visitors that should be displayed
     */
    private void displayVisitors(List<Visitor> visitorsToDisplay) {
        if (visitorsToDisplay.isEmpty()) {
            System.out.println("  (no visitors)");
            return;
        }
        for (Visitor visitor : visitorsToDisplay) {
            System.out.println("  - " + visitor);
        }
    }

    /**
     * Checks an attraction identifier and returns it unchanged when it is
     * acceptable. An attraction identifier stores digits only, so the park can use
     * it as the key of a map and print it without ambiguity.
     *
     * @param identifierToCheck the identifier that should be checked
     * @return the same identifier when it is acceptable
     * @throws IllegalArgumentException when the identifier is null, empty or not made of digits
     */
    private static String checkAttractionIdentifier(String identifierToCheck) {
        if (identifierToCheck == null || identifierToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction identifier is required.");
        }
        String trimmedIdentifier = identifierToCheck.trim(); // the identifier without spaces around it
        for (int index = 0; index < trimmedIdentifier.length(); index++) {
            if (Character.isDigit(trimmedIdentifier.charAt(index)) == false) {
                throw new IllegalArgumentException(
                        "The attraction identifier \"" + trimmedIdentifier + "\" must store digits only.");
            }
        }
        return trimmedIdentifier;
    }
}
