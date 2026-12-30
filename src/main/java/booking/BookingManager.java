package booking;

import java.util.Objects;

public class BookingManager {
    private final IPaymentGateway paymentGateway;
    private final INotificationService notifications;
    private final IEventRepository repository;
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    public BookingManager(IPaymentGateway paymentGateway, INotificationService notifications,
                          IEventRepository repository) {
        this.paymentGateway = Objects.requireNonNull(paymentGateway);
        this.notifications = Objects.requireNonNull(notifications);
        this.repository = Objects.requireNonNull(repository);
    }

    public BookingResult book(BookingRequest request) {
        if (!isValid(request)) {
            return BookingResult.failure(BookingResult.Status.INVALID_REQUEST);
        }
        final int discountPercentage;
        try {
            discountPercentage = discountCalculator.calculate(request.customerType(),
                    request.totalOrdersInLastYear(), request.subscribedToNewsletter());
        } catch (IllegalArgumentException ex) {
            return BookingResult.failure(BookingResult.Status.INVALID_REQUEST);
        }
        if (repository.isSoldOut(request.eventId())) {
            return BookingResult.failure(BookingResult.Status.SOLD_OUT);
        }
        long subtotal = totalAmount(request);
        long discountInCents = subtotal * discountPercentage / 100;
        long amount = subtotal - discountInCents;
        try {
            String transaction = paymentGateway.processPayment(request.customerId(), amount);
            if (transaction == null || transaction.isBlank()) {
                return BookingResult.failure(BookingResult.Status.PAYMENT_FAILED);
            }
            Booking booking = new Booking(request.customerId(), request.eventId(),
                    request.ticketQuantity(), amount, transaction);
            repository.saveBooking(booking);
            notifications.sendConfirmation(booking);
            return BookingResult.success(transaction);
        } catch (PaymentException ex) {
            return BookingResult.failure(BookingResult.Status.PAYMENT_FAILED);
        }
    }

    private boolean isValid(BookingRequest request) {
        return request != null && request.customerId() != null && !request.customerId().isBlank()
                && request.eventId() != null && !request.eventId().isBlank()
                && request.ticketQuantity() >= 1 && request.ticketQuantity() <= 5
                && request.pricePerTicketInCents() > 0;
    }

    private long totalAmount(BookingRequest request) {
        return (long) request.ticketQuantity() * request.pricePerTicketInCents();
    }
}
