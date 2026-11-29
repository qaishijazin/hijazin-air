package hijazinair.service;

public class StandardPricing implements PricingStrategy {

    @Override
    public String getName() {
        return "Standard fare";
    }

    @Override
    public double adjust(double fare) {
        return fare;
    }
}
