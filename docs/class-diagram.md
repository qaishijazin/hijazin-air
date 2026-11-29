# UML class diagram – Hijazin Air

The diagram is written in [Mermaid](https://mermaid.js.org/). GitHub and GitLab render it automatically
when you open this file; the text below is also the editable source.
`+` = public, `-` = private.

```mermaid
classDiagram
    direction LR

    class SeatClass {
        <<abstract>>
        +getCode() String
        +getName() String
        +getPriceMultiplier() double
        +getFreeBaggageKg() int
        +getTotalSeats() int
        +getSeatPrefix() char
        +getRefundPercent() int
        +isValidSeat(String) boolean
        +all()$ List~SeatClass~
        +fromCode(String)$ SeatClass
    }
    class EconomyClass
    class BusinessClass
    class FirstClass
    SeatClass <|-- EconomyClass
    SeatClass <|-- BusinessClass
    SeatClass <|-- FirstClass

    class Destination {
        -String code
        -String city
        -String country
    }

    class Flight {
        -String flightNumber
        -LocalDateTime departure
        -int durationMinutes
        -double basePrice
        -Set~String~ takenSeats
        +getId() String
        +getFreeSeats(SeatClass) List~String~
        +reserveSeat(SeatClass, String) String
        +releaseSeat(String) void
        +compareTo(Flight) int
    }
    Flight ..|> Comparable

    class Passenger {
        -String name
        -String passportNumber
        -String email
    }

    class Booking {
        -String reference
        -String seatNumber
        -int extraBags
        -double totalPrice
        -BookingStatus status
        +checkIn() void
        +cancel() void
        +getRefundAmount() double
        +getSummary() String
    }

    class Meal {
        <<enumeration>>
        STANDARD
        VEGETARIAN
        HALAL
        GOURMET
    }
    class BookingStatus {
        <<enumeration>>
        CONFIRMED
        CHECKED_IN
        CANCELLED
    }
    class BookingException {
        <<checked exception>>
    }
    BookingException --|> Exception

    class PricingStrategy {
        <<interface>>
        +getName() String
        +adjust(double) double
    }
    class StandardPricing
    class PeakPricing
    class PromoPricing
    PricingStrategy <|.. StandardPricing
    PricingStrategy <|.. PeakPricing
    PricingStrategy <|.. PromoPricing

    class BookingService {
        -List~Flight~ flights
        -List~Booking~ bookings
        +searchFlights(String, String, LocalDate) List~Flight~
        +chooseStrategy(LocalDate, String) PricingStrategy
        +calculatePrice(...) double
        +createBooking(...) Booking
        +findBooking(String, String) Booking
        +checkIn(Booking) void
        +cancelBooking(Booking) double
    }

    class BookingRepository {
        -Path file
        +save(List~Booking~) void
        +load(List~Flight~) List~Booking~
    }

    class FlightGenerator {
        +destinations()$ List~Destination~
        +generateFlights(LocalDate)$ List~Flight~
    }

    class ConsoleApp {
        +main(String[])$ void
        +run() void
    }

    %% relationships with multiplicities
    Flight "*" --> "1" Destination : origin
    Flight "*" --> "1" Destination : destination
    Booking "1" *-- "1" Passenger : composition
    Booking "*" --> "1" Flight : books
    Booking "*" --> "1" SeatClass : travels in
    Booking "*" --> "1" Meal
    Booking "*" --> "1" BookingStatus
    BookingService "1" o-- "*" Flight : aggregation
    BookingService "1" o-- "*" Booking : aggregation
    BookingService ..> PricingStrategy : uses (Strategy pattern)
    BookingService --> "1" BookingRepository
    ConsoleApp --> "1" BookingService
    ConsoleApp ..> FlightGenerator
    FlightGenerator ..> Flight : creates
```

## Where the Strategy pattern is
`PricingStrategy` (interface) is implemented by `StandardPricing`, `PeakPricing` and `PromoPricing`.
`BookingService` is the context: it picks one (`chooseStrategy`) and calls `adjust(...)` inside `calculatePrice(...)`.
