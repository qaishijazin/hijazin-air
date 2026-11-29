package hijazinair.domain;

public class EconomyClass extends SeatClass {

    @Override
    public String getCode() {
        return "ECONOMY";
    }

    @Override
    public String getName() {
        return "Economy";
    }

    @Override
    public double getPriceMultiplier() {
        return 1.0;
    }

    @Override
    public int getFreeBaggageKg() {
        return 20;
    }

    @Override
    public int getTotalSeats() {
        return 30;
    }

    @Override
    public char getSeatPrefix() {
        return 'E';
    }

    @Override
    public int getRefundPercent() {
        return 50;
    }
}
