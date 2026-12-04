import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * This class manages the whole collection of attractions in the park. It can
 * register attractions, find one directly by its identifier, report how busy each
 * attraction has been, and count the distinct visitors that the park has served
 * today.
 *
 * <p>The attractions are held in a {@link LinkedHashMap}, which gives a single
 * lookup step from an identifier to its attraction and also keeps the attractions
 * in the order in which they were registered, so a report always prints in the
 * same order. The distinct visitors are counted with a {@link HashSet}: the
 * history of an attraction may hold the same visitor several times, but the set
 * keeps each person only once, using {@link Visitor#equals(Object)} and
 * {@link Visitor#hashCode()}.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class ThemePark {

    private final Map<String, Attraction> attractionsById; // the attractions of the park, keyed by identifier

    private final AtomicInteger visitorsServedAcrossPark; // the park-wide tally that the concurrent attractions update

    /**
     * Creates an empty park with no attractions and no visitors served yet.
     */
    public ThemePark() {
        this.attractionsById = new LinkedHashMap<>();
        this.visitorsServedAcrossPark = new AtomicInteger(0);
    }

    /**
     * Registers one attraction in the park. Every identifier may be used only once,
     * because the park must be able to find an attraction directly by its
     * identifier.
     *
     * @param attraction the attraction that should be registered
     * @return true when the attraction was registered, or false when its identifier is already used
     * @throws IllegalArgumentException when no attraction is supplied
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required to register.");
        }
        String identifier = attraction.getAttractionIdentifier(); // the key under which the attraction will be stored
        if (attractionsById.containsKey(identifier)) {
            System.out.println("[Park] cannot register " + attraction.getAttractionLabel()
                    + ": identifier " + identifier + " is already in use.");
            return false;
        }
        attractionsById.put(identifier, attraction);
        System.out.println("[Park] registered " + attraction.getAttractionLabel() + ".");
        return true;
    }

    /**
     * Finds one attraction directly by its identifier. A single map lookup is
     * enough, so the park never has to search through every attraction.
     *
     * @param attractionIdentifier the identifier of the attraction
     * @return the attraction with that identifier, or null when the park has none
     * @throws IllegalArgumentException when no identifier is supplied
     */
    public Attraction findAttraction(String attractionIdentifier) {
        if (attractionIdentifier == null || attractionIdentifier.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction identifier is required to search.");
        }
        return attractionsById.get(attractionIdentifier.trim());
    }

    /**
     * Looks one attraction up by its identifier and reports the result. This method
     * is the readable version of {@link #findAttraction(String)} that the main
     * method uses.
     *
     * @param attractionIdentifier the identifier of the attraction
     * @return the attraction with that identifier, or null when the park has none
     */
    public Attraction lookUpAttraction(String attractionIdentifier) {
        Attraction foundAttraction = findAttraction(attractionIdentifier); // the result of the map lookup
        if (foundAttraction == null) {
            System.out.println("[Park] no attraction has the identifier " + attractionIdentifier + ".");
            return null;
        }
        System.out.println("[Park] found " + foundAttraction.getAttractionLabel() + " by identifier "
                + foundAttraction.getAttractionIdentifier() + ".");
        return foundAttraction;
    }

    /**
     * Reports how many seats each attraction has served so far. The same visitor
     * attending the same attraction twice counts as two seats, because seats count
     * services rather than people.
     */
    public void printAttractionReport() {
        System.out.println("[Park] attraction report (" + attractionsById.size() + " attraction(s)):");
        if (attractionsById.isEmpty()) {
            System.out.println("  (the park has no attractions)");
            return;
        }
        for (Attraction attraction : attractionsById.values()) {
            System.out.println("  " + attraction.getAttractionLabel() + ": "
                    + attraction.getVisitorsServedCount() + " seat(s) served, "
                    + attraction.getCycleCount() + " cycle(s) run, "
                    + attraction.getWaitingLineSize() + " waiting, "
                    + "operator " + (attraction.getOperator() == null
                            ? "none" : attraction.getOperator().getPersonName()));
        }
    }

    /**
     * Counts the distinct visitors that the park has served today. Every visitor in
     * every history is added to one set, so a visitor who attended several
     * attractions, or the same attraction several times, is counted only once.
     *
     * @return the number of different visitors that the park has admitted
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>(); // the set that removes duplicate visitors
        for (Attraction attraction : attractionsById.values()) {
            distinctVisitors.addAll(attraction.getVisitHistory());
        }
        System.out.println("[Park] distinct visitors served today: " + distinctVisitors.size()
                + " (seat count across all attractions: " + countSeatsServed() + ").");
        return distinctVisitors.size();
    }

    /**
     * Counts every seat that all attractions have served, so the park can compare
     * the number of services with the number of different visitors.
     *
     * @return the total number of visitors served across all attractions
     */
    public int countSeatsServed() {
        int totalSeats = 0; // the sum of the history sizes of every attraction
        for (Attraction attraction : attractionsById.values()) {
            totalSeats += attraction.getVisitorsServedCount();
        }
        return totalSeats;
    }

    /**
     * Returns the number of attractions that are registered in the park.
     *
     * @return the number of registered attractions
     */
    public int getAttractionCount() {
        return attractionsById.size();
    }

    /**
     * Returns a copy of all of the attractions in registration order, so outside
     * code can read them without being able to change the map itself.
     *
     * @return a copy of the registered attractions
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractionsById.values());
    }

    /**
     * Adds the number of visitors that one attraction served to the park-wide
     * tally. The tally is an {@link AtomicInteger} because several attractions
     * update it at the same time while the park runs concurrently; an ordinary int
     * could lose updates when two threads read and write it together.
     *
     * @param servedVisitors the number of visitors that were just served
     * @throws IllegalArgumentException when the number is negative
     */
    public void recordVisitorsServed(int servedVisitors) {
        if (servedVisitors < 0) {
            throw new IllegalArgumentException("The number of served visitors cannot be negative.");
        }
        if (servedVisitors > 0) {
            visitorsServedAcrossPark.addAndGet(servedVisitors);
        }
    }

    /**
     * Returns the park-wide tally of visitors served during the concurrent run.
     *
     * @return the number of visitors served across the whole park
     */
    public int getVisitorsServedAcrossPark() {
        return visitorsServedAcrossPark.get();
    }

    /**
     * Sets the park-wide tally back to zero, so a demonstration can start again
     * from a known value.
     */
    public void resetVisitorsServedAcrossPark() {
        visitorsServedAcrossPark.set(0);
    }

    /**
     * Returns the reading of the park-wide tally as text, for a report.
     *
     * @return the park-wide tally written as a sentence
     */
    public String formatVisitorsServedAcrossPark() {
        return "visitors served across the park: " + visitorsServedAcrossPark.get();
    }
}
