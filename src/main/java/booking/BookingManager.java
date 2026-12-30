package booking;

import java.util.Objects;

public class BookingManager {
    private final IPaymentGateway paymentGateway;
    private final INotificationService notifications;
    private final IEventRepository repository;

    public BookingManager(IPaymentGateway paymentGateway, INotificationService notifications,
                          IEventRepository repository) {
        this.paymentGateway = Objects.requireNonNull(paymentGateway);
        this.notifications = Objects.requireNonNull(notifications);
        this.repository = Objects.requireNonNull(repository);
    }

    public BookingResult book(BookingRequest request) {
        throw new UnsupportedOperationException("Booking behavior not implemented yet");
    }
}
