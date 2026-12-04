import java.util.Comparator;

/**
 * This class compares two visitors by their names and then by their identifiers.
 * The name is the first piece of information and the identifier decides the order
 * when two visitors have the same name, so the comparison always produces a
 * stable order.
 *
 * <p>A separate comparator is used instead of the natural ordering in
 * {@link Visitor#compareTo(Visitor)} because the park needs two independent ways
 * to present the same visit history: by age, which is the natural ordering, and
 * by name, which is this comparator. The two orderings do not affect each
 * other.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name and then by identifier.
     *
     * @param firstVisitor the first visitor to compare
     * @param secondVisitor the second visitor to compare
     * @return a negative number when the first visitor comes first, zero when both
     *         values are equal, or a positive number when the second visitor comes first
     */
    @Override
    public int compare(Visitor firstVisitor, Visitor secondVisitor) {
        int nameComparison = firstVisitor.getPersonName().compareTo(secondVisitor.getPersonName()); // the result of comparing the names
        if (nameComparison != 0) {
            return nameComparison;
        }
        return firstVisitor.getPersonIdentifier().compareTo(secondVisitor.getPersonIdentifier()); // the result of comparing the identifiers
    }
}
