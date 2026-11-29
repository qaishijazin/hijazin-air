package hijazinair.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACTION: the contract every travel class must follow.
 * EconomyClass, BusinessClass and FirstClass extend this class and OVERRIDE
 * the abstract methods, so the rest of the program can treat them all as a
 * "SeatClass" (polymorphism).
 */
public abstract class SeatClass {

    /** Short code saved in the data file, e.g. "ECONOMY". */
    public abstract String getCode();

    /** Name shown to the customer. */
    public abstract String getName();

    /** The base fare is multiplied by this number. */
    public abstract double getPriceMultiplier();

    /** Free checked baggage in kg. */
    public abstract int getFreeBaggageKg();

    /** Number of seats of this class on every flight. */
    public abstract int getTotalSeats();

    /** First letter of the seat label, e.g. 'E' for E1, E2, ... */
    public abstract char getSeatPrefix();

    /** Percentage of the ticket price refunded when the booking is cancelled. */
    public abstract int getRefundPercent();

    /** True if the label (like "E12") is a real seat of this class. */
    public boolean isValidSeat(String label) {
        if (label == null || label.length() < 2 || label.charAt(0) != getSeatPrefix()) {
            return false;
        }
        try {
            int number = Integer.parseInt(label.substring(1));
            return number >= 1 && number <= getTotalSeats();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** All classes, in the order they are shown in menus. */
    public static List<SeatClass> all() {
        List<SeatClass> list = new ArrayList<>();
        list.add(new EconomyClass());
        list.add(new BusinessClass());
        list.add(new FirstClass());
        return list;
    }

    /** Turns a saved code back into an object. */
    public static SeatClass fromCode(String code) throws BookingException {
        for (SeatClass seatClass : all()) {
            if (seatClass.getCode().equalsIgnoreCase(code)) {
                return seatClass;
            }
        }
        throw new BookingException("Unknown travel class: " + code);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SeatClass && ((SeatClass) other).getCode().equals(getCode());
    }

    @Override
    public int hashCode() {
        return getCode().hashCode();
    }

    @Override
    public String toString() {
        return getName();
    }
}
