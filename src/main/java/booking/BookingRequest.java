package booking;

public record BookingRequest(String customerId, String eventId, int ticketQuantity,
                             int pricePerTicketInCents, CustomerType customerType,
                             int totalOrdersInLastYear, boolean subscribedToNewsletter) {
    /** Compatibility constructor for the original booking tests and callers. */
    public BookingRequest(String customerId, String eventId, int ticketQuantity, int pricePerTicketInCents) {
        this(customerId, eventId, ticketQuantity, pricePerTicketInCents, CustomerType.NEW, 0, false);
    }
}
