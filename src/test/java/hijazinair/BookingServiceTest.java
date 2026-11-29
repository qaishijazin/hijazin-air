package hijazinair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hijazinair.domain.Booking;
import hijazinair.domain.BookingException;
import hijazinair.domain.BookingStatus;
import hijazinair.domain.BusinessClass;
import hijazinair.domain.EconomyClass;
import hijazinair.domain.FirstClass;
import hijazinair.domain.Flight;
import hijazinair.domain.Meal;
import hijazinair.domain.Passenger;
import hijazinair.domain.SeatClass;
import hijazinair.persistence.BookingRepository;
import hijazinair.service.BookingService;
import hijazinair.service.FlightGenerator;
import hijazinair.service.PeakPricing;
import hijazinair.service.PricingStrategy;
import hijazinair.service.PromoPricing;
import hijazinair.service.StandardPricing;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookingServiceTest {

    @TempDir
    Path tempDir;

    private List<Flight> flights;
    private BookingService service;
    private String dataFile;

    @BeforeEach
    void setUp() {
        flights = FlightGenerator.generateFlights(LocalDate.now());
        dataFile = tempDir.resolve("bookings.txt").toString();
        service = new BookingService(flights, new BookingRepository(dataFile));
    }

    private Passenger passenger() throws BookingException {
        return new Passenger("Omar Hijazin", "A1234567", "omar@example.com");
    }

    @Test
    void seatClassesBehaveDifferently() {
        SeatClass[] classes = {new EconomyClass(), new BusinessClass(), new FirstClass()};
        assertEquals(1.0, classes[0].getPriceMultiplier());
        assertEquals(2.5, classes[1].getPriceMultiplier());
        assertEquals(40, classes[2].getFreeBaggageKg());
    }

    @Test
    void pricingStrategiesChangeTheFare() {
        assertEquals(100.0, new StandardPricing().adjust(100.0), 0.001);
        assertEquals(125.0, new PeakPricing().adjust(100.0), 0.001);
        assertEquals(85.0, new PromoPricing().adjust(100.0), 0.001);
    }

    @Test
    void promoCodeSelectsPromoStrategyAndBadCodeFails() throws BookingException {
        PricingStrategy s = service.chooseStrategy(LocalDate.of(2026, 3, 1), BookingService.PROMO_CODE);
        assertTrue(s instanceof PromoPricing);
        assertThrows(BookingException.class, () -> service.chooseStrategy(LocalDate.of(2026, 3, 1), "FAKE"));
        assertTrue(service.chooseStrategy(LocalDate.of(2026, 7, 1), "") instanceof PeakPricing);
    }

    @Test
    void invalidPassengerIsRejected() {
        assertThrows(BookingException.class, () -> new Passenger("X", "A1234567", "a@b.com"));
        assertThrows(BookingException.class, () -> new Passenger("Omar", "12", "a@b.com"));
        assertThrows(BookingException.class, () -> new Passenger("Omar", "A1234567", "not-an-email"));
    }

    @Test
    void bookingCalculatesPriceWithBagsAndMeal() throws BookingException {
        Flight flight = flights.get(0);
        PricingStrategy standard = new StandardPricing();
        Booking b = service.createBooking(flight, passenger(), new BusinessClass(), null, 2, Meal.GOURMET, standard);
        double expected = flight.getBasePrice() * 2.5 + 2 * BookingService.EXTRA_BAG_PRICE + 18.0;
        assertEquals(expected, b.getTotalPrice(), 0.01);
        assertEquals("B1", b.getSeatNumber());
    }

    @Test
    void tooManyBagsThrowsDomainException() {
        assertThrows(BookingException.class, () -> service.createBooking(flights.get(0), passenger(),
                new EconomyClass(), null, 4, Meal.STANDARD, new StandardPricing()));
    }

    @Test
    void cannotBookTakenSeatOrFullClass() throws BookingException {
        Flight flight = flights.get(0);
        SeatClass first = new FirstClass();
        service.createBooking(flight, passenger(), first, "F1", 0, Meal.STANDARD, new StandardPricing());
        assertThrows(BookingException.class, () ->
                service.createBooking(flight, passenger(), first, "F1", 0, Meal.STANDARD, new StandardPricing()));

        for (int i = 0; i < 3; i++) {   // fill the other 3 first-class seats
            service.createBooking(flight, passenger(), first, null, 0, Meal.STANDARD, new StandardPricing());
        }
        assertThrows(BookingException.class, () ->
                service.createBooking(flight, passenger(), first, null, 0, Meal.STANDARD, new StandardPricing()));
    }

    @Test
    void cancelFreesSeatAndRefundDependsOnClass() throws BookingException {
        Flight flight = flights.get(0);
        Booking b = service.createBooking(flight, passenger(), new EconomyClass(), "E3", 0, Meal.STANDARD,
                new StandardPricing());
        double refund = service.cancelBooking(b);
        assertEquals(b.getTotalPrice() * 0.5, refund, 0.01);
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
        assertTrue(flight.getFreeSeats(new EconomyClass()).contains("E3"));
        assertThrows(BookingException.class, () -> service.cancelBooking(b));
    }

    @Test
    void checkInWorksOnceAndBlocksCancel() throws BookingException {
        Booking b = service.createBooking(flights.get(0), passenger(), new EconomyClass(), null, 0, Meal.HALAL,
                new StandardPricing());
        service.checkIn(b);
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
        assertThrows(BookingException.class, () -> service.checkIn(b));
        assertThrows(BookingException.class, () -> service.cancelBooking(b));
    }

    @Test
    void findBookingNeedsCorrectPassport() throws BookingException {
        Booking b = service.createBooking(flights.get(0), passenger(), new EconomyClass(), null, 0, Meal.STANDARD,
                new StandardPricing());
        assertEquals(b, service.findBooking(b.getReference(), "a1234567"));
        assertThrows(BookingException.class, () -> service.findBooking(b.getReference(), "WRONG123"));
    }

    @Test
    void bookingsSurviveRestart() throws BookingException {
        Flight flight = flights.get(0);
        Booking b = service.createBooking(flight, passenger(), new BusinessClass(), "B2", 1, Meal.VEGETARIAN,
                new StandardPricing());

        // simulate restarting the program: new flights, new service, same file
        List<Flight> newFlights = FlightGenerator.generateFlights(LocalDate.now());
        BookingService restarted = new BookingService(newFlights, new BookingRepository(dataFile));
        restarted.loadBookings();

        Booking loaded = restarted.findBooking(b.getReference(), "A1234567");
        assertEquals("B2", loaded.getSeatNumber());
        assertEquals(b.getTotalPrice(), loaded.getTotalPrice(), 0.001);
        assertTrue(!newFlights.get(0).getFreeSeats(new BusinessClass()).contains("B2"));
    }

    @Test
    void searchFindsRouteAndSortsByDeparture() {
        List<Flight> found = service.searchFlights("AMM", "DXB", null);
        assertEquals(FlightGenerator.DAYS_AHEAD, found.size());
        assertTrue(found.get(0).compareTo(found.get(1)) < 0);
        assertEquals(1, service.searchFlights("AMM", "DXB", LocalDate.now().plusDays(2)).size());
        assertTrue(service.searchFlights("DXB", "LHR", null).isEmpty());
    }
}
