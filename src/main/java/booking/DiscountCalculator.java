package booking;

/** Computes the capped discount percentage for valid customer information. */
public class DiscountCalculator {
    public int calculate(CustomerType type, int orders, boolean subscribed) {
        if (type == null || orders < 0 || (type == CustomerType.NEW && orders >= 10)) {
            throw new IllegalArgumentException("Invalid customer type or order history");
        }
        int typeBonus = switch (type) {
            case NEW -> 0;
            case REGULAR -> 3;
            case PREMIUM -> 5;
        };
        int discount = 5 + typeBonus + (subscribed ? 2 : 0) + (orders >= 10 ? 5 : 0);
        return Math.min(15, discount);
    }
}
