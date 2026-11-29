package hijazinair.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One flight on one date. A flight knows which of its seats are already taken.
 * Implements Comparable so flights can be sorted by departure time.
 */
public class Flight implements Comparable<Flight> {

    private final String flightNumber;
    private final Destination origin;        // association: a flight has 1 origin
    private final Destination destination;   // association: a flight has 1 destination
    private final LocalDateTime departure;
    private final int durationMinutes;
    private final double basePrice;          // economy fare
    private final Set<String> takenSeats = new HashSet<>();

    public Flight(String flightNumber, Destination origin, Destination destination,
                  LocalDateTime departure, int durationMinutes, double basePrice) {
        if (durationMinutes <= 0 || basePrice <= 0) {
            throw new IllegalArgumentException("Duration and price must be positive.");
        }
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.durationMinutes = durationMinutes;
        this.basePrice = basePrice;
    }

    /** Unique id, e.g. "HJ102-2026-12-01" (the same flight number flies every day). */
    public String getId() {
        return flightNumber + "-" + departure.toLocalDate();
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public Destination getOrigin() {
        return origin;
    }

    public Destination getDestination() {
        return destination;
    }

    public LocalDateTime getDeparture() {
        return departure;
    }

    public LocalDateTime getArrival() {
        return departure.plusMinutes(durationMinutes);
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getBasePrice() {
        return basePrice;
    }

    /** Seat labels of the given class that nobody has booked yet. */
    public List<String> getFreeSeats(SeatClass seatClass) {
        List<String> free = new ArrayList<>();
        for (int i = 1; i <= seatClass.getTotalSeats(); i++) {
            String label = seatClass.getSeatPrefix() + String.valueOf(i);
            if (!takenSeats.contains(label)) {
                free.add(label);
            }
        }
        return free;
    }

    public int seatsLeft(SeatClass seatClass) {
        return getFreeSeats(seatClass).size();
    }

    /**
     * Reserves a seat. If wantedSeat is null the first free seat is used.
     * Throws BookingException if the seat does not exist, is taken, or the class is full.
     */
    public String reserveSeat(SeatClass seatClass, String wantedSeat) throws BookingException {
        if (wantedSeat == null) {
            List<String> free = getFreeSeats(seatClass);
            if (free.isEmpty()) {
                throw new BookingException(seatClass.getName() + " is sold out on flight " + flightNumber + ".");
            }
            wantedSeat = free.get(0);
        }
        wantedSeat = wantedSeat.toUpperCase();
        if (!seatClass.isValidSeat(wantedSeat)) {
            throw new BookingException("Seat " + wantedSeat + " does not exist in " + seatClass.getName() + ".");
        }
        if (!takenSeats.add(wantedSeat)) {
            throw new BookingException("Seat " + wantedSeat + " is already taken.");
        }
        return wantedSeat;
    }

    public void releaseSeat(String seat) {
        takenSeats.remove(seat);
    }

    /** Natural order: earlier departures first. */
    @Override
    public int compareTo(Flight other) {
        return departure.compareTo(other.departure);
    }

    @Override
    public String toString() {
        return flightNumber + " " + origin.getCode() + " -> " + destination.getCode() + " " + departure;
    }
}
