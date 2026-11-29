package hijazinair.persistence;

import hijazinair.domain.Booking;
import hijazinair.domain.BookingException;
import hijazinair.domain.BookingStatus;
import hijazinair.domain.Flight;
import hijazinair.domain.Meal;
import hijazinair.domain.Passenger;
import hijazinair.domain.SeatClass;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves and loads bookings in a plain text file, one booking per line:
 * reference;name;passport;email;flightId;CLASS;seat;bags;MEAL;price;STATUS
 */
public class BookingRepository {

    private final Path file;

    public BookingRepository(String fileName) {
        this.file = Path.of(fileName);
    }

    /** Writes all bookings to the file (try-with-resources closes the file for us). */
    public void save(List<Booking> bookings) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (Booking b : bookings) {
                writer.write(String.join(";",
                        b.getReference(),
                        b.getPassenger().getName(),
                        b.getPassenger().getPassportNumber(),
                        b.getPassenger().getEmail(),
                        b.getFlight().getId(),
                        b.getSeatClass().getCode(),
                        b.getSeatNumber(),
                        String.valueOf(b.getExtraBags()),
                        b.getMeal().name(),
                        String.valueOf(b.getTotalPrice()),
                        b.getStatus().name()));
                writer.newLine();
            }
        }
    }

    /**
     * Reads the bookings back. Lines that are broken, or that belong to a
     * flight that is no longer in the timetable, are skipped.
     */
    public List<Booking> load(List<Flight> flights) throws IOException {
        List<Booking> bookings = new ArrayList<>();
        if (!Files.exists(file)) {
            return bookings;   // first run: nothing saved yet
        }

        Map<String, Flight> flightById = new HashMap<>();
        for (Flight f : flights) {
            flightById.put(f.getId(), f);
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Booking booking = parseLine(line, flightById);
                    if (booking != null) {
                        bookings.add(booking);
                    }
                } catch (BookingException | RuntimeException e) {
                    // broken line -> ignore it and keep reading
                }
            }
        }
        return bookings;
    }

    private Booking parseLine(String line, Map<String, Flight> flightById) throws BookingException {
        String[] p = line.split(";");
        if (p.length != 11) {
            return null;
        }
        Flight flight = flightById.get(p[4]);
        if (flight == null) {
            return null;   // flight is in the past / not in timetable any more
        }
        Passenger passenger = new Passenger(p[1], p[2], p[3]);
        SeatClass seatClass = SeatClass.fromCode(p[5]);
        BookingStatus status = BookingStatus.valueOf(p[10]);
        if (status != BookingStatus.CANCELLED) {
            flight.reserveSeat(seatClass, p[6]);   // mark the seat as taken again
        }
        return new Booking(p[0], passenger, flight, seatClass, p[6], Integer.parseInt(p[7]),
                Meal.valueOf(p[8]), Double.parseDouble(p[9]), status);
    }
}
