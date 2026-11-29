package hijazinair.service;

/** Promo code fare: 15% off. */
public class PromoPricing implements PricingStrategy {

    @Override
    public String getName() {
        return "Promo code fare (-15%)";
    }

    @Override
    public double adjust(double fare) {
        return fare * 0.85;
    }
}
