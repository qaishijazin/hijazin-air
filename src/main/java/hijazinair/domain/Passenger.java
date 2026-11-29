package hijazinair.domain;

/**
 * A passenger. The constructor checks the data, so an invalid Passenger
 * object can never exist (encapsulation).
 */
public class Passenger {

    private final String name;
    private final String passportNumber;
    private final String email;

    public Passenger(String name, String passportNumber, String email) throws BookingException {
        if (name == null || !name.trim().matches("[A-Za-z][A-Za-z .'-]{1,49}")) {
            throw new BookingException("Name must be 2-50 letters (no digits or special symbols).");
        }
        if (passportNumber == null || !passportNumber.trim().matches("[A-Za-z0-9]{6,9}")) {
            throw new BookingException("Passport number must be 6-9 letters/digits.");
        }
        if (email == null || !email.trim().matches("[^@;\\s]+@[^@;\\s]+\\.[^@;\\s]+")) {
            throw new BookingException("Email address is not valid.");
        }
        this.name = name.trim();
        this.passportNumber = passportNumber.trim().toUpperCase();
        this.email = email.trim();
    }

    public String getName() {
        return name;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public String getEmail() {
        return email;
    }
}
