package hijazinair.service;

/**
 * DESIGN PATTERN: Strategy.
 * Each pricing policy (normal, peak season, promo) is one class that
 * implements this interface. BookingService can use any of them without
 * knowing which one it is.
 */
public interface PricingStrategy {

    /** Name shown to the customer, e.g. "Peak season (+25%)". */
    String getName();

    /** Takes the fare (base price x class multiplier) and returns the adjusted fare. */
    double adjust(double fare);
}
