package hijazinair.service;

/** Summer and December travel costs 25% more. */
public class PeakPricing implements PricingStrategy {

    @Override
    public String getName() {
        return "Peak season fare (+25%)";
    }

    @Override
    public double adjust(double fare) {
        return fare * 1.25;
    }
}
