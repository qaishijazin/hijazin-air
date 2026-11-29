package hijazinair.domain;

/** Meal choices a passenger can pick while booking. */
public enum Meal {
    STANDARD("Standard meal", 0.0),
    VEGETARIAN("Vegetarian meal", 0.0),
    HALAL("Halal meal", 0.0),
    GOURMET("Gourmet meal (extra)", 18.0);

    private final String label;
    private final double price;

    Meal(String label, double price) {
        this.label = label;
        this.price = price;
    }

    public String getLabel() {
        return label;
    }

    public double getPrice() {
        return price;
    }
}
