package hijazinair.domain;

/**
 * Custom CHECKED exception. It is thrown whenever a Hijazin Air business rule
 * is broken (flight full, bad passport number, too many bags, ...).
 */
public class BookingException extends Exception {

    public BookingException(String message) {
        super(message);
    }
}
