package movieticketing.enums;

public enum SeatType {
    REGULAR(100.0),
    PREMIUM(150.0),
    VIP(250.0),
    RECLINER(300.0);

    private final double basePrice;

    SeatType(double basePrice) {
        this.basePrice = basePrice;
    }

    public double getBasePrice() {
        return basePrice;
    }
}
