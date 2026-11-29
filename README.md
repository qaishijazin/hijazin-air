# Hijazin Air – Airline Booking System (Java, console)

A console application for a made-up airline, **Hijazin Air** (hub: Amman, Jordan).
Customers can browse destinations, search flights, choose a travel class, seat, baggage and meal,
book, view their e-ticket, check in online and cancel. Bookings are saved to a text file and
restored the next time the program starts.

Project for *Programming 2 – Java OOP Projectwork* (open theme).

## Prerequisites
- Java 17 or newer (JDK)
- Maven 3.8+

## Build, test and run
```bash
mvn clean package          # compiles, runs the JUnit tests, creates target/hijazin-air-1.0.0.jar
mvn test                   # only run the tests
java -jar target/hijazin-air-1.0.0.jar
```
Bookings are stored in `bookings.txt` in the folder you start the program from (it is git-ignored).
Delete that file to start with no bookings.

## Features (what the "website" offers)
| Menu | What it does |
|---|---|
| Destinations | 12 airports (Amman hub + 11 cities) |
| Travel classes, baggage & meals | Economy / Business / First: price, free baggage, seats, refund %; extra bags; meals |
| Search flights | By route and optional date, sorted by departure, price or duration; shows seats left per class |
| Book a flight | Passenger details (validated), class, seat (own choice or automatic), extra bags, meal, promo code, price summary, confirmation, e-ticket with booking reference |
| View my booking | Booking reference + passport number |
| Online check-in | Changes status to `CHECKED_IN`, shows boarding pass |
| Cancel a booking | Frees the seat and refunds a percentage that depends on the class |

Pricing: `base price × class multiplier`, adjusted by the pricing strategy, `+ $40 per extra bag + meal price`.
Peak season (Jun–Aug, Dec) is +25 %. Promo code `HIJAZIN15` gives −15 %.

### Sample usage
```
*** Welcome to HIJAZIN AIR ***
4) Book a flight  ->  from 1 (Amman) to 5 (Doha), date 2026-11-12
Pick a flight: 1 -> enter name, passport, email -> class 2 (Business) -> seat B3
-> 1 extra bag -> Halal meal -> promo HIJAZIN15 -> total $358.75 -> y
Booking confirmed! Keep your reference: HJT7CK8S
```

## Implemented requirements
| Requirement | Where |
|---|---|
| Encapsulation | All fields `private`, validated constructors (`Passenger`, `Flight`), access through getters |
| Abstraction | `SeatClass` (abstract class), `PricingStrategy` (interface) |
| Inheritance + polymorphism | `EconomyClass`, `BusinessClass`, `FirstClass` extend `SeatClass` and override price multiplier, baggage, seats and refund %; `StandardPricing`, `PeakPricing`, `PromoPricing` implement `PricingStrategy` – the one used is chosen at runtime |
| Relationships | `Booking` → 1 `Passenger` (composition), `Booking` → 1 `Flight` (association), `Flight` → 2 `Destination`, `BookingService` → many `Flight` / `Booking` (aggregation) – see `docs/class-diagram.md` |
| Collections & generics | `ArrayList<Flight>`, `HashMap<String, Flight>`, `HashSet<String>`; sorting with `Comparable` (`Flight.compareTo`), `Comparator.comparingDouble` and a lambda |
| Exceptions | Custom checked `BookingException` (full flight, taken seat, bad passport, too many bags, bad promo code, ...) |
| Persistence | Text file `bookings.txt`, read/written with try-with-resources (`BookingRepository`) |
| Tests | JUnit 5 in `src/test` (12 tests) |
| Build | Maven (`pom.xml`) |

## Design pattern: **Strategy**
*Problem:* the ticket price depends on rules that change (peak season, promo codes). Putting
`if/else` blocks into the booking code would make it messy.

*Solution:* each pricing rule is its own class behind one interface.

| Role | Class |
|---|---|
| Strategy interface | `PricingStrategy` |
| Concrete strategies | `StandardPricing`, `PeakPricing`, `PromoPricing` |
| Context (uses the strategy) | `BookingService.calculatePrice(...)` / `createBooking(...)` |
| Strategy selection at runtime | `BookingService.chooseStrategy(date, promoCode)` |

*Benefit:* a new rule (e.g. student discount) is just one new class – `BookingService` does not change.

## Project structure
```
src/main/java/hijazinair/
  domain/       Flight, Booking, Passenger, Destination, SeatClass (+3 subclasses), Meal, BookingStatus, BookingException
  service/      BookingService, FlightGenerator, PricingStrategy (+3 strategies)
  persistence/  BookingRepository
  ui/           ConsoleApp (main)
src/test/java/hijazinair/BookingServiceTest.java
docs/           class-diagram.md (UML), user-stories.md, design.md
```

## Contributors
- Qais Hijazin

## License
MIT – see `LICENSE`.
