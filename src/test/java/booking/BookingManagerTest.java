package booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static booking.BookingResult.Status.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingManagerTest {
    private IPaymentGateway gateway;
    private INotificationService notifications;
    private IEventRepository repository;
    private BookingManager manager;

    @BeforeEach
    void setUp() {
        gateway = mock(IPaymentGateway.class);
        notifications = mock(INotificationService.class);
        repository = mock(IEventRepository.class);
        manager = new BookingManager(gateway, notifications, repository);
    }

    @Test
    void successfulBookingChargesSavesAndConfirmsExactlyOnce() throws PaymentException {
        BookingRequest request = new BookingRequest("C1", "E1", 3, 2500);
        when(repository.isSoldOut("E1")).thenReturn(false);
        when(gateway.processPayment("C1", 7500L)).thenReturn("TX-1");

        BookingResult result = manager.book(request);

        assertEquals(new BookingResult(SUCCESS, "TX-1"), result);
        Booking expected = new Booking("C1", "E1", 3, 7500L, "TX-1");
        InOrder order = inOrder(repository, gateway, notifications);
        order.verify(repository).isSoldOut("E1");
        order.verify(gateway).processPayment("C1", 7500L);
        order.verify(repository).saveBooking(expected);
        order.verify(notifications).sendConfirmation(expected);
        verifyNoMoreInteractions(repository, gateway, notifications);
    }
}
