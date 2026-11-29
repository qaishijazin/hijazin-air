package hijazinair.domain;

public class FirstClass extends SeatClass {

    @Override
    public String getCode() {
        return "FIRST";
    }

    @Override
    public String getName() {
        return "First Class";
    }

    @Override
    public double getPriceMultiplier() {
        return 4.0;
    }

    @Override
    public int getFreeBaggageKg() {
        return 40;
    }

    @Override
    public int getTotalSeats() {
        return 4;
    }

    @Override
    public char getSeatPrefix() {
        return 'F';
    }

    @Override
    public int getRefundPercent() {
        return 100;
    }
}
