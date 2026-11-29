package hijazinair.domain;

/**
 * A booking links ONE passenger to ONE flight (association), in ONE travel class.
 * The booking cannot exist without its passenger (composition) and refers to
 * a flight owned by the airline schedule (aggregation).
 */
public class Booking {

    private final String reference;
    private final Passenger passenger;
    private final Flight flight;
    private final SeatClass seatClass;
    private final String seatNumber;
    private final int extraBags;
    private final Meal meal;
    private final double totalPrice;
    private BookingStatus status;

    public Booking(String reference, Passenger passenger, Flight flight, SeatClass seatClass,
                   String seatNumber, int extraBags, Meal meal, double totalPrice, BookingStatus status) {
        this.reference = reference;
        this.passenger = passenger;
        this.flight = flight;
        this.seatClass = seatClass;
        this.seatNumber = seatNumber;
        this.extraBags = extraBags;
        this.meal = meal;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public String getReference() {
        return reference;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public int getExtraBags() {
        return extraBags;
    }

    public Meal getMeal() {
        return meal;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    /** Total free baggage + 23 kg for every extra bag. */
    public int getBaggageAllowanceKg() {
        return seatClass.getFreeBaggageKg() + extraBags * 23;
    }

    /** How much money the customer gets back if they cancel (depends on the class!). */
    public double getRefundAmount() {
        return totalPrice * seatClass.getRefundPercent() / 100.0;
    }

    public void checkIn() throws BookingException {
        if (status != BookingStatus.CONFIRMED) {
            throw new BookingException("Check-in is only possible for confirmed bookings (status: " + status + ").");
        }
        status = BookingStatus.CHECKED_IN;
    }

    public void cancel() throws BookingException {
        if (status == BookingStatus.CANCELLED) {
            throw new BookingException("This booking is already cancelled.");
        }
        if (status == BookingStatus.CHECKED_IN) {
            throw new BookingException("You already checked in, so this booking can no longer be cancelled.");
        }
        status = BookingStatus.CANCELLED;
        flight.releaseSeat(seatNumber);
    }

    /** Text used for the e-ticket / booking details screen. */
    public String getSummary() {
        return "==============================================\n"
                + "  HIJAZIN AIR  -  E-TICKET\n"
                + "==============================================\n"
                + String.format("  Booking ref : %s  (%s)%n", reference, status)
                + String.format("  Passenger   : %s (passport %s)%n", passenger.getName(), passenger.getPassportNumber())
                + String.format("  Email       : %s%n", passenger.getEmail())
                + String.format("  Flight      : %s  %s -> %s%n", flight.getFlightNumber(),
                        flight.getOrigin().getCity(), flight.getDestination().getCity())
                + String.format("  Departs     : %s%n", flight.getDeparture().toString().replace('T', ' '))
                + String.format("  Arrives     : %s%n", flight.getArrival().toString().replace('T', ' '))
                + String.format("  Class/Seat  : %s / %s%n", seatClass.getName(), seatNumber)
                + String.format("  Baggage     : %d kg (%d extra bag(s))%n", getBaggageAllowanceKg(), extraBags)
                + String.format("  Meal        : %s%n", meal.getLabel())
                + String.format("  Total paid  : $%.2f%n", totalPrice)
                + "==============================================";
    }
}
