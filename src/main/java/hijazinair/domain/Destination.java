package hijazinair.domain;

/** An airport / city that Hijazin Air flies to. Immutable. */
public class Destination {

    private final String code;     // e.g. "AMM"
    private final String city;     // e.g. "Amman"
    private final String country;  // e.g. "Jordan"

    public Destination(String code, String city, String country) {
        this.code = code;
        this.city = city;
        this.country = country;
    }

    public String getCode() {
        return code;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public String toString() {
        return city + " (" + code + "), " + country;
    }
}
