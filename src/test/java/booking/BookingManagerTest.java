package booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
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

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void invalidRequestUsesNoDependency(String label, BookingRequest request) {
        assertEquals(new BookingResult(INVALID_REQUEST, null), manager.book(request));
        verifyNoInteractions(repository, gateway, notifications);
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
            Arguments.of("null request", null),
            Arguments.of("null customer", new BookingRequest(null, "E1", 1, 100)),
            Arguments.of("empty customer", new BookingRequest("", "E1", 1, 100)),
            Arguments.of("blank customer", new BookingRequest("  ", "E1", 1, 100)),
            Arguments.of("null event", new BookingRequest("C1", null, 1, 100)),
            Arguments.of("empty event", new BookingRequest("C1", "", 1, 100)),
            Arguments.of("blank event", new BookingRequest("C1", "  ", 1, 100)),
            Arguments.of("quantity below 1", new BookingRequest("C1", "E1", 0, 100)),
            Arguments.of("quantity above 5", new BookingRequest("C1", "E1", 6, 100)),
            Arguments.of("zero price", new BookingRequest("C1", "E1", 1, 0)),
            Arguments.of("negative price", new BookingRequest("C1", "E1", 1, -1))
        );
    }
}
