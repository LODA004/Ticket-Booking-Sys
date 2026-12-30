package booking;

public record BookingResult(Status status, String transactionId) {
    public enum Status { SUCCESS, INVALID_REQUEST, SOLD_OUT, PAYMENT_FAILED }

    public static BookingResult success(String transactionId) {
        return new BookingResult(Status.SUCCESS, transactionId);
    }

    public static BookingResult failure(Status status) {
        return new BookingResult(status, null);
    }
}
