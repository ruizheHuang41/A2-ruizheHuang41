/**
 * This class stores the details that every person in the theme park shares.
 * A person always has an identifier that stores digits only, a full name and an
 * age. The class is abstract because the park only ever employs staff and admits
 * visitors; there is no such thing as a person who is neither.
 *
 * <p>The fields are private and the class has no setters, so outside code can
 * read a person's details through the getters but can never replace them with an
 * invalid value. Every value is checked once, in the constructor, and after that
 * the object can only hold a valid state.</p>
 *
 * @author Ruizhe Huang
 * @version 1.0
 */
public abstract class Person {

    private final String personIdentifier; // the identifier of the person, which stores digits only

    private final String personName; // the full name of the person

    private final int personAge; // the age of the person in whole years

    /**
     * Creates a person after every shared detail has been checked.
     *
     * @param personIdentifier the identifier of the person, which must store digits only
     * @param personName the full name of the person
     * @param personAge the age of the person in whole years
     * @throws IllegalArgumentException when an identifier, a name or an age is not acceptable
     */
    protected Person(String personIdentifier, String personName, int personAge) {
        this.personIdentifier = checkIdentifier(personIdentifier);
        this.personName = checkName(personName);
        this.personAge = checkAge(personAge);
    }

    /**
     * Returns the identifier of the person.
     *
     * @return the identifier of the person
     */
    public String getPersonIdentifier() {
        return personIdentifier;
    }

    /**
     * Returns the full name of the person.
     *
     * @return the full name of the person
     */
    public String getPersonName() {
        return personName;
    }

    /**
     * Returns the age of the person.
     *
     * @return the age of the person in whole years
     */
    public int getPersonAge() {
        return personAge;
    }

    /**
     * Checks an identifier and returns it unchanged when it is acceptable.
     * An identifier must exist and must store digits only, so an identifier such
     * as "12a3" is rejected instead of being stored.
     *
     * @param identifierToCheck the identifier that should be checked
     * @return the same identifier when it is acceptable
     * @throws IllegalArgumentException when the identifier is null, empty or not made of digits
     */
    public static String checkIdentifier(String identifierToCheck) {
        if (identifierToCheck == null || identifierToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("An identifier is required.");
        }
        String trimmedIdentifier = identifierToCheck.trim(); // the identifier without spaces around it
        for (int index = 0; index < trimmedIdentifier.length(); index++) {
            if (Character.isDigit(trimmedIdentifier.charAt(index)) == false) {
                throw new IllegalArgumentException(
                        "The identifier \"" + trimmedIdentifier + "\" must store digits only.");
            }
        }
        return trimmedIdentifier;
    }

    /**
     * Checks a name and returns it without spaces around it.
     *
     * @param nameToCheck the name that should be checked
     * @return the name without spaces around it
     * @throws IllegalArgumentException when the name is null or empty
     */
    public static String checkName(String nameToCheck) {
        if (nameToCheck == null || nameToCheck.trim().isEmpty()) {
            throw new IllegalArgumentException("A name is required.");
        }
        return nameToCheck.trim();
    }

    /**
     * Checks an age and returns it unchanged when it is acceptable. The park
     * accepts ages from 0 to 120, which keeps every later calculation sensible.
     *
     * @param ageToCheck the age that should be checked
     * @return the same age when it is acceptable
     * @throws IllegalArgumentException when the age is below 0 or above 120
     */
    public static int checkAge(int ageToCheck) {
        if (ageToCheck < 0 || ageToCheck > 120) {
            throw new IllegalArgumentException("The age " + ageToCheck + " must be between 0 and 120.");
        }
        return ageToCheck;
    }

    /**
     * Builds the shared details of this person in a readable form. The subclasses
     * add their own details to the end of this text.
     *
     * @return the identifier, name and age of this person
     */
    @Override
    public String toString() {
        return personName + " (ID " + personIdentifier + ", age " + personAge + ")";
    }
}
