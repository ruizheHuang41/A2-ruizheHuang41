/**
 * This class represents one visitor of the theme park. A visitor is a person
 * with a ticket type, which is the extra information that only a visitor needs.
 * Two visitors are the same person when their identifiers are equal, so the
 * identifiers decide equality and hashing; the name and the age never do.
 *
 * <p>Visitors are ordered by age, from the youngest to the oldest. When two
 * visitors have the same age the identifiers decide the order, so a sorted list
 * is always in exactly the same order and a sorted collection never treats two
 * different visitors as duplicates just because they are the same age.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The ticket type that is used when the caller does not choose one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    private final String visitorTicketType; // the kind of ticket that this visitor holds

    /**
     * Creates a visitor with a chosen ticket type.
     *
     * @param visitorIdentifier the identifier of the visitor, which must store digits only
     * @param visitorName the full name of the visitor
     * @param visitorAge the age of the visitor in whole years
     * @param visitorTicketType the kind of ticket that the visitor holds
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Visitor(String visitorIdentifier, String visitorName, int visitorAge, String visitorTicketType) {
        super(visitorIdentifier, visitorName, visitorAge);
        this.visitorTicketType = checkTicketType(visitorTicketType);
    }

    /**
     * Creates a visitor who holds the default day pass. This second constructor
     * is useful when the caller does not know or does not care about the ticket
     * type, because the class supplies a sensible value instead of forcing every
     * caller to repeat the same text.
     *
     * @param visitorIdentifier the identifier of the visitor, which must store digits only
     * @param visitorName the full name of the visitor
     * @param visitorAge the age of the visitor in whole years
     * @throws IllegalArgumentException when a detail is not acceptable
     */
    public Visitor(String visitorIdentifier, String visitorName, int visitorAge) {
        this(visitorIdentifier, visitorName, visitorAge, DEFAULT_TICKET_TYPE);
    }

    /**
     * Returns the ticket type of this visitor.
     *
     * @return the ticket type of this visitor
     */
    public String getVisitorTicketType() {
        return visitorTicketType;
    }

    /**
     * Compares this visitor with another visitor by age. Younger visitors come
     * first. When both visitors have the same age, the identifier decides the
     * order so the comparison never reports two different visitors as equal.
     *
     * @param otherVisitor the visitor that this visitor is compared with
     * @return a negative number when this visitor is younger, zero when the age and
     *         the identifier are equal, or a positive number when this visitor is older
     */
    @Override
    public int compareTo(Visitor otherVisitor) {
        int ageComparison = Integer.compare(getPersonAge(), otherVisitor.getPersonAge()); // the result of comparing the ages
        if (ageComparison != 0) {
            return ageComparison;
        }
        return getPersonIdentifier().compareTo(otherVisitor.getPersonIdentifier()); // the result of comparing the identifiers
    }

    /**
     * Two visitors are the same person when their identifiers are equal. The name
     * and the age are not used, because the park may know two different people
     * with the same name, or the same person twice with slightly different details.
     *
     * @param otherObject the object that this visitor is compared with
     * @return true when the other object is a visitor with the same identifier
     */
    @Override
    public boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject instanceof Visitor == false) {
            return false;
        }
        Visitor otherVisitor = (Visitor) otherObject; // the other object seen as a visitor
        return getPersonIdentifier().equals(otherVisitor.getPersonIdentifier());
    }

    /**
     * Returns a hash code that is consistent with equals, because it is built
     * from the identifier only. A HashSet or a HashMap can now recognise two
     * visitor objects that describe the same person.
     *
     * @return the hash code of the identifier of this visitor
     */
    @Override
    public int hashCode() {
        return getPersonIdentifier().hashCode();
    }

    /**
     * Builds all of the details of this visitor in a readable form, so printing a
     * visitor object shows the shared details and the ticket type.
     *
     * @return the details of this visitor
     */
    @Override
    public String toString() {
        return "Visitor: " + super.toString() + ", ticket type: " + visitorTicketType;
    }

    /**
     * Checks a ticket type and returns it without spaces around it.
     *
     * @param ticketTypeToCheck the ticket type that should be checked
     * @return the ticket type without spaces around it
     * @throws IllegalArgumentException when the ticket type is null or empty
     */
    private static String checkTicketType(String ticketTypeToCheck) {
        if (ticketTypeToCheck == null || ticketTypeToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket type is required.");
        }
        return ticketTypeToCheck.trim();
    }
}
