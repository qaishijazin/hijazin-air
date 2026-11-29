package hijazinair.ui;

import hijazinair.domain.Booking;
import hijazinair.domain.BookingException;
import hijazinair.domain.Destination;
import hijazinair.domain.Flight;
import hijazinair.domain.Meal;
import hijazinair.domain.Passenger;
import hijazinair.domain.SeatClass;
import hijazinair.persistence.BookingRepository;
import hijazinair.service.BookingService;
import hijazinair.service.FlightGenerator;
import hijazinair.service.PricingStrategy;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/** The text menu of the Hijazin Air "website". Only talks to the user; all logic is in BookingService. */
public class ConsoleApp {

    private final Scanner in = new Scanner(System.in);
    private final BookingService service;
    private final List<Destination> destinations = FlightGenerator.destinations();

    public ConsoleApp(BookingService service) {
        this.service = service;
    }

    public static void main(String[] args) {
        BookingRepository repository = new BookingRepository("bookings.txt");
        BookingService service = new BookingService(FlightGenerator.generateFlights(LocalDate.now()), repository);
        try {
            service.loadBookings();
        } catch (BookingException e) {
            System.out.println("Warning: " + e.getMessage());
        }
        new ConsoleApp(service).run();
    }

    // ------------------------------------------------------------------ menu

    public void run() {
        System.out.println("\n*** Welcome to HIJAZIN AIR - Fly the Arabian way ***");
        boolean running = true;
        while (running) {
            System.out.println("\n----- MAIN MENU -----");
            System.out.println("1) Destinations");
            System.out.println("2) Travel classes, baggage & meals");
            System.out.println("3) Search flights");
            System.out.println("4) Book a flight");
            System.out.println("5) View my booking");
            System.out.println("6) Online check-in");
            System.out.println("7) Cancel a booking");
            System.out.println("0) Exit");
            int choice = readInt("Choose: ", 0, 7);
            switch (choice) {
                case 1 -> showDestinations();
                case 2 -> showClassInfo();
                case 3 -> searchAndList();
                case 4 -> bookFlight();
                case 5 -> viewBooking();
                case 6 -> checkIn();
                case 7 -> cancelBooking();
                default -> running = false;
            }
        }
        System.out.println("Thank you for choosing Hijazin Air. Goodbye!");
    }

    // ------------------------------------------------------ information pages

    private void showDestinations() {
        System.out.println("\n--- Our destinations (hub: Amman) ---");
        for (int i = 0; i < destinations.size(); i++) {
            System.out.printf("%2d) %s%n", i + 1, destinations.get(i));
        }
    }

    private void showClassInfo() {
        System.out.println("\n--- Travel classes ---");
        System.out.printf("%-12s %-8s %-10s %-6s %-8s%n", "Class", "Fare", "Free bags", "Seats", "Refund");
        for (SeatClass sc : SeatClass.all()) {
            System.out.printf("%-12s x%-7.1f %-10s %-6d %d%%%n", sc.getName(), sc.getPriceMultiplier(),
                    sc.getFreeBaggageKg() + " kg", sc.getTotalSeats(), sc.getRefundPercent());
        }
        System.out.printf("%nExtra bags: $%.0f per 23 kg bag (max %d per booking).%n",
                BookingService.EXTRA_BAG_PRICE, BookingService.MAX_EXTRA_BAGS);
        System.out.println("Meals:");
        for (Meal m : Meal.values()) {
            System.out.printf("  - %s%s%n", m.getLabel(), m.getPrice() > 0 ? " ($" + m.getPrice() + ")" : " (free)");
        }
        System.out.println("Peak season (Jun-Aug, Dec): +25%.  Promo code " + BookingService.PROMO_CODE + ": -15%.");
    }

    // ---------------------------------------------------------------- search

    /** Asks route, date and sort order, prints the flights and returns them. */
    private List<Flight> searchAndList() {
        showDestinations();
        int from = readInt("Fly from (number): ", 1, destinations.size());
        int to = readInt("Fly to (number): ", 1, destinations.size());
        if (from == to) {
            System.out.println("Origin and destination must be different.");
            return List.of();
        }

        LocalDate date = null;
        String dateText = readLine("Date yyyy-MM-dd (ENTER = any date): ");
        if (!dateText.isEmpty()) {
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException e) {
                System.out.println("That is not a valid date. Use the format 2026-12-01.");
                return List.of();
            }
        }
        int sort = readInt("Sort by: 1) departure  2) price  3) duration : ", 1, 3);

        List<Flight> flights = service.searchFlights(destinations.get(from - 1).getCode(),
                destinations.get(to - 1).getCode(), date);
        if (flights.isEmpty()) {
            System.out.println("No flights found. (We only fly to/from Amman - try a trip via AMM.)");
            return flights;
        }

        // sorting with Comparator / lambda
        Comparator<Flight> comparator;
        if (sort == 2) {
            comparator = Comparator.comparingDouble(Flight::getBasePrice);
        } else if (sort == 3) {
            comparator = (a, b) -> Integer.compare(a.getDurationMinutes(), b.getDurationMinutes());
        } else {
            comparator = Comparator.naturalOrder();
        }
        flights.sort(comparator);

        System.out.println("\n--- Flights found ---");
        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            System.out.printf("%2d) %-6s %s -> %s | dep %s | arr %s | %dh%02dm | from $%.2f%n",
                    i + 1, f.getFlightNumber(), f.getOrigin().getCode(), f.getDestination().getCode(),
                    f.getDeparture().toString().replace('T', ' '), f.getArrival().toString().replace('T', ' '),
                    f.getDurationMinutes() / 60, f.getDurationMinutes() % 60, f.getBasePrice());
            StringBuilder seats = new StringBuilder("      seats left: ");
            for (SeatClass sc : SeatClass.all()) {
                seats.append(sc.getName()).append(" ").append(f.seatsLeft(sc)).append("   ");
            }
            System.out.println(seats);
        }
        return flights;
    }

    // --------------------------------------------------------------- booking

    private void bookFlight() {
        List<Flight> flights = searchAndList();
        if (flights.isEmpty()) {
            return;
        }
        int number = readInt("Pick a flight number (0 = back): ", 0, flights.size());
        if (number == 0) {
            return;
        }
        Flight flight = flights.get(number - 1);

        try {
            Passenger passenger = askPassenger();
            SeatClass seatClass = askSeatClass(flight);
            String seat = askSeat(flight, seatClass);
            int bags = readInt("Extra 23 kg bags (0-" + BookingService.MAX_EXTRA_BAGS + "): ",
                    0, BookingService.MAX_EXTRA_BAGS);
            Meal meal = askMeal();
            PricingStrategy strategy = askPricing(flight);

            double price = service.calculatePrice(flight, seatClass, bags, meal, strategy);
            System.out.printf("%nPricing: %s%nTotal price: $%.2f%n", strategy.getName(), price);
            String answer = readLine("Confirm booking? (y/n): ");
            if (!answer.equalsIgnoreCase("y")) {
                System.out.println("Booking cancelled. Nothing was charged.");
                return;
            }

            Booking booking = service.createBooking(flight, passenger, seatClass, seat, bags, meal, strategy);
            System.out.println("\nBooking confirmed! Keep your reference: " + booking.getReference());
            System.out.println(booking.getSummary());
        } catch (BookingException e) {
            System.out.println("Could not complete booking: " + e.getMessage());
        }
    }

    private Passenger askPassenger() {
        System.out.println("\n--- Passenger details ---");
        while (true) {
            String name = readLine("Full name: ");
            String passport = readLine("Passport number: ");
            String email = readLine("Email: ");
            try {
                return new Passenger(name, passport, email);
            } catch (BookingException e) {
                System.out.println("Problem: " + e.getMessage() + " Please try again.");
            }
        }
    }

    private SeatClass askSeatClass(Flight flight) {
        List<SeatClass> classes = SeatClass.all();
        System.out.println("\n--- Choose your travel class ---");
        for (int i = 0; i < classes.size(); i++) {
            SeatClass sc = classes.get(i);
            System.out.printf("%d) %-12s from $%.2f | %d kg free baggage | %d seats left%n", i + 1, sc.getName(),
                    flight.getBasePrice() * sc.getPriceMultiplier(), sc.getFreeBaggageKg(), flight.seatsLeft(sc));
        }
        while (true) {
            SeatClass chosen = classes.get(readInt("Class: ", 1, classes.size()) - 1);
            if (flight.seatsLeft(chosen) > 0) {
                return chosen;
            }
            System.out.println(chosen.getName() + " is sold out. Choose another class.");
        }
    }

    private String askSeat(Flight flight, SeatClass seatClass) {
        System.out.println("Free seats: " + String.join(" ", flight.getFreeSeats(seatClass)));
        String seat = readLine("Seat (e.g. " + seatClass.getSeatPrefix() + "5) or ENTER for automatic: ");
        return seat.isEmpty() ? null : seat;
    }

    private Meal askMeal() {
        Meal[] meals = Meal.values();
        System.out.println("\n--- Choose your meal ---");
        for (int i = 0; i < meals.length; i++) {
            System.out.printf("%d) %s%n", i + 1, meals[i].getLabel());
        }
        return meals[readInt("Meal: ", 1, meals.length) - 1];
    }

    private PricingStrategy askPricing(Flight flight) {
        while (true) {
            String code = readLine("Promo code (ENTER for none): ");
            try {
                return service.chooseStrategy(flight.getDeparture().toLocalDate(), code);
            } catch (BookingException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // -------------------------------------------------- manage existing bookings

    private Booking askExistingBooking() {
        String reference = readLine("Booking reference: ");
        String passport = readLine("Passport number: ");
        try {
            return service.findBooking(reference, passport);
        } catch (BookingException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    private void viewBooking() {
        Booking booking = askExistingBooking();
        if (booking != null) {
            System.out.println(booking.getSummary());
        }
    }

    private void checkIn() {
        Booking booking = askExistingBooking();
        if (booking == null) {
            return;
        }
        try {
            service.checkIn(booking);
            System.out.println("Check-in complete! Your boarding pass:");
            System.out.println(booking.getSummary());
        } catch (BookingException e) {
            System.out.println("Check-in failed: " + e.getMessage());
        }
    }

    private void cancelBooking() {
        Booking booking = askExistingBooking();
        if (booking == null) {
            return;
        }
        System.out.println(booking.getSummary());
        System.out.printf("Cancelling a %s booking refunds %d%% = $%.2f%n", booking.getSeatClass().getName(),
                booking.getSeatClass().getRefundPercent(), booking.getRefundAmount());
        if (!readLine("Really cancel? (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Your booking was kept.");
            return;
        }
        try {
            double refund = service.cancelBooking(booking);
            System.out.printf("Booking cancelled. Refund of $%.2f will be paid to your card.%n", refund);
        } catch (BookingException e) {
            System.out.println("Cancel failed: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------- input helpers

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {      // input ended (Ctrl+D or piped input)
            System.out.println("\nGoodbye!");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    /** Keeps asking until the user types a whole number between min and max. */
    private int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
