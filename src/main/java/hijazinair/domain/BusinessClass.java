package hijazinair.domain;

public class BusinessClass extends SeatClass {

    @Override
    public String getCode() {
        return "BUSINESS";
    }

    @Override
    public String getName() {
        return "Business";
    }

    @Override
    public double getPriceMultiplier() {
        return 2.5;
    }

    @Override
    public int getFreeBaggageKg() {
        return 30;
    }

    @Override
    public int getTotalSeats() {
        return 8;
    }

    @Override
    public char getSeatPrefix() {
        return 'B';
    }

    @Override
    public int getRefundPercent() {
        return 80;
    }
}
