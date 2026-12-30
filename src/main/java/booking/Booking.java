package booking;

/** The paid booking recorded and sent for confirmation. All amounts are in cents. */
public record Booking(String customerId, String eventId, int ticketQuantity,
                      long amountInCents, String transactionId) {}
