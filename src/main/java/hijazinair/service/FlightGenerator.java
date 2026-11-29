package hijazinair.service;

import hijazinair.domain.Destination;
import hijazinair.domain.Flight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates the Hijazin Air timetable. Amman (AMM) is our hub, so every
 * flight goes either FROM Amman or TO Amman. Flights run every day for
 * the next 30 days.
 */
public class FlightGenerator {

    public static final int DAYS_AHEAD = 30;

    private static final Destination HUB = new Destination("AMM", "Amman", "Jordan");

    // code, city, country, economy price (USD), flight minutes
    private static final String[][] ROUTES = {
            {"AQJ", "Aqaba", "Jordan", "60", "45"},
            {"CAI", "Cairo", "Egypt", "120", "90"},
            {"RUH", "Riyadh", "Saudi Arabia", "130", "120"},
            {"DOH", "Doha", "Qatar", "150", "150"},
            {"DXB", "Dubai", "UAE", "180", "200"},
            {"IST", "Istanbul", "Turkey", "210", "180"},
            {"FCO", "Rome", "Italy", "300", "240"},
            {"BUD", "Budapest", "Hungary", "320", "240"},
            {"CDG", "Paris", "France", "360", "270"},
            {"LHR", "London", "United Kingdom", "380", "300"},
            {"JFK", "New York", "USA", "820", "780"}
    };

    /** All destinations, hub first. */
    public static List<Destination> destinations() {
        List<Destination> list = new ArrayList<>();
        list.add(HUB);
        for (String[] r : ROUTES) {
            list.add(new Destination(r[0], r[1], r[2]));
        }
        return list;
    }

    /** Builds the timetable starting tomorrow. */
    public static List<Flight> generateFlights(LocalDate today) {
        List<Flight> flights = new ArrayList<>();
        for (int i = 0; i < ROUTES.length; i++) {
            String[] r = ROUTES[i];
            Destination other = new Destination(r[0], r[1], r[2]);
            double price = Double.parseDouble(r[3]);
            int minutes = Integer.parseInt(r[4]);

            String outNumber = "HJ" + (100 + 2 * i);      // Amman -> city
            String backNumber = "HJ" + (101 + 2 * i);     // city -> Amman
            LocalTime outTime = LocalTime.of(6 + i % 12, 30);
            LocalTime backTime = LocalTime.of(13 + i % 8, 0);

            for (int day = 1; day <= DAYS_AHEAD; day++) {
                LocalDate date = today.plusDays(day);
                flights.add(new Flight(outNumber, HUB, other, LocalDateTime.of(date, outTime), minutes, price));
                flights.add(new Flight(backNumber, other, HUB, LocalDateTime.of(date, backTime), minutes, price));
            }
        }
        return flights;
    }
}
