package hijazinair.service;

import hijazinair.domain.Booking;
import hijazinair.domain.BookingException;
import hijazinair.domain.BookingStatus;
import hijazinair.domain.Flight;
import hijazinair.domain.Meal;
import hijazinair.domain.Passenger;
import hijazinair.domain.SeatClass;
import hijazinair.persistence.BookingRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * All the airline logic: searching flights, pricing, booking, check-in, cancelling.
 * This is the "context" of the Strategy pattern: it receives a PricingStrategy
 * and uses it to calculate prices.
 */
public class BookingService {

    public static final int MAX_EXTRA_BAGS = 3;
    public static final double EXTRA_BAG_PRICE = 40.0;   // per 23 kg bag
    public static final String PROMO_CODE = "HIJAZIN15";

    private final List<Flight> flights;                       // aggregation: 1 service -> many flights
    private final List<Booking> bookings = new ArrayList<>(); // aggregation: 1 service -> many bookings
    private final BookingRepository repository;
    private final Random random = new Random();

    public BookingService(List<Flight> flights, BookingRepository repository) {
        this.flights = flights;
        this.repository = repository;
    }

    /** Loads saved bookings from the file. */
    public void loadBookings() throws BookingException {
        try {
            bookings.addAll(repository.load(flights));
        } catch (IOException e) {
            throw new BookingException("Could not read saved bookings: " + e.getMessage());
        }
    }

    private void saveBookings() throws BookingException {
        try {
            repository.save(bookings);
        } catch (IOException e) {
            throw new BookingException("Could not save bookings: " + e.getMessage());
        }
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(bookings);
    }

    // ---------------------------------------------------------------- search

    /** Flights from origin to destination. date may be null = any date. */
    public List<Flight> searchFlights(String originCode, String destinationCode, LocalDate date) {
        List<Flight> result = new ArrayList<>();
        for (Flight f : flights) {
            boolean sameRoute = f.getOrigin().getCode().equals(originCode)
                    && f.getDestination().getCode().equals(destinationCode);
            boolean sameDate = date == null || f.getDeparture().toLocalDate().equals(date);
            if (sameRoute && sameDate) {
                result.add(f);
            }
        }
        result.sort(null);   // natural order (Comparable): earliest first
        return result;
    }

    // --------------------------------------------------------------- pricing

    /** Picks the pricing strategy at runtime: promo code, peak season or standard. */
    public PricingStrategy chooseStrategy(LocalDate travelDate, String promoCode) throws BookingException {
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            if (promoCode.trim().equalsIgnoreCase(PROMO_CODE)) {
                return new PromoPricing();
            }
            throw new BookingException("Promo code '" + promoCode.trim() + "' is not valid.");
        }
        Month month = travelDate.getMonth();
        if (month == Month.JUNE || month == Month.JULY || month == Month.AUGUST || month == Month.DECEMBER) {
            return new PeakPricing();
        }
        return new StandardPricing();
    }

    /** Fare (class + strategy) + extra bags + meal. */
    public double calculatePrice(Flight flight, SeatClass seatClass, int extraBags, Meal meal,
                                 PricingStrategy strategy) {
        double fare = flight.getBasePrice() * seatClass.getPriceMultiplier();
        fare = strategy.adjust(fare);
        double total = fare + extraBags * EXTRA_BAG_PRICE + meal.getPrice();
        return Math.round(total * 100.0) / 100.0;
    }

    // --------------------------------------------------------------- booking

    public Booking createBooking(Flight flight, Passenger passenger, SeatClass seatClass, String wantedSeat,
                                 int extraBags, Meal meal, PricingStrategy strategy) throws BookingException {
        if (extraBags < 0 || extraBags > MAX_EXTRA_BAGS) {
            throw new BookingException("You can add 0 to " + MAX_EXTRA_BAGS + " extra bags.");
        }
        String seat = flight.reserveSeat(seatClass, wantedSeat);   // throws if full / taken
        double price = calculatePrice(flight, seatClass, extraBags, meal, strategy);
        Booking booking = new Booking(newReference(), passenger, flight, seatClass, seat,
                extraBags, meal, price, BookingStatus.CONFIRMED);
        bookings.add(booking);
        saveBookings();
        return booking;
    }

    /** Finds a booking by reference. The passport must match (our simple "login"). */
    public Booking findBooking(String reference, String passport) throws BookingException {
        for (Booking b : bookings) {
            if (b.getReference().equalsIgnoreCase(reference.trim())) {
                if (b.getPassenger().getPassportNumber().equalsIgnoreCase(passport.trim())) {
                    return b;
                }
                break;
            }
        }
        throw new BookingException("No booking found with that reference and passport number.");
    }

    public void checkIn(Booking booking) throws BookingException {
        booking.checkIn();
        saveBookings();
    }

    /** Cancels the booking and returns the refund amount. */
    public double cancelBooking(Booking booking) throws BookingException {
        booking.cancel();
        saveBookings();
        return booking.getRefundAmount();
    }

    private String newReference() {
        String letters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        String ref;
        do {
            StringBuilder sb = new StringBuilder("HJ");
            for (int i = 0; i < 6; i++) {
                sb.append(letters.charAt(random.nextInt(letters.length())));
            }
            ref = sb.toString();
        } while (referenceExists(ref));
        return ref;
    }

    private boolean referenceExists(String ref) {
        for (Booking b : bookings) {
            if (b.getReference().equals(ref)) {
                return true;
            }
        }
        return false;
    }
}
