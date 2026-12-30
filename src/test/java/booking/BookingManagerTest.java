package booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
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
        when(gateway.processPayment("C1", 7125L)).thenReturn("TX-1");

        BookingResult result = manager.book(request);

        assertEquals(new BookingResult(SUCCESS, "TX-1"), result);
        Booking expected = new Booking("C1", "E1", 3, 7125L, "TX-1");
        InOrder order = inOrder(repository, gateway, notifications);
        order.verify(repository).isSoldOut("E1");
        order.verify(gateway).processPayment("C1", 7125L);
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

    @Test
    void soldOutStopsBeforePayment() {
        when(repository.isSoldOut("E1")).thenReturn(true);
        assertEquals(new BookingResult(SOLD_OUT, null),
                manager.book(new BookingRequest("C1", "E1", 1, 100)));
        verify(repository).isSoldOut("E1");
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(gateway, notifications);
    }

    @Test
    void failedPaymentDoesNotSaveOrNotify() throws PaymentException {
        when(repository.isSoldOut("E1")).thenReturn(false);
        when(gateway.processPayment("C1", 7125L)).thenThrow(new PaymentException("Declined"));
        assertEquals(new BookingResult(PAYMENT_FAILED, null),
                manager.book(new BookingRequest("C1", "E1", 3, 2500)));
        verify(repository).isSoldOut("E1");
        verify(gateway).processPayment("C1", 7125L);
        verifyNoMoreInteractions(repository, gateway);
        verifyNoInteractions(notifications);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void missingTransactionIdIsPaymentFailure(String transactionId) throws PaymentException {
        when(repository.isSoldOut("E1")).thenReturn(false);
        when(gateway.processPayment("C1", 95L)).thenReturn(transactionId);
        assertEquals(new BookingResult(PAYMENT_FAILED, null),
                manager.book(new BookingRequest("C1", "E1", 1, 100)));
        verify(repository).isSoldOut("E1");
        verify(gateway).processPayment("C1", 95L);
        verifyNoMoreInteractions(repository, gateway);
        verifyNoInteractions(notifications);
    }

    @ParameterizedTest
    @MethodSource("validQuantityBoundaries")
    void acceptsQuantityBoundariesAndUsesLongAmounts(int quantity, int price, long total)
            throws PaymentException {
        when(repository.isSoldOut("E1")).thenReturn(false);
        when(gateway.processPayment("C1", total)).thenReturn("TX-B");
        assertEquals(new BookingResult(SUCCESS, "TX-B"),
                manager.book(new BookingRequest("C1", "E1", quantity, price)));
        verify(repository).isSoldOut("E1");
        verify(gateway).processPayment("C1", total);
        Booking expected = new Booking("C1", "E1", quantity, total, "TX-B");
        verify(repository).saveBooking(expected);
        verify(notifications).sendConfirmation(expected);
        verifyNoMoreInteractions(repository, gateway, notifications);
    }

    static Stream<Arguments> validQuantityBoundaries() {
        return Stream.of(Arguments.of(1, 1, 1L),
                        Arguments.of(5, Integer.MAX_VALUE, 10200547324L));
    }

    @Test
    void passesDiscountedAndRoundedAmountToPaymentGateway() throws PaymentException {
        BookingRequest request = new BookingRequest("C1", "E1", 1, 505,
                CustomerType.NEW, 0, true);
        when(repository.isSoldOut("E1")).thenReturn(false);
        when(gateway.processPayment("C1", 470L)).thenReturn("TX-D");

        assertEquals(new BookingResult(SUCCESS, "TX-D"), manager.book(request));

        Booking expected = new Booking("C1", "E1", 1, 470L, "TX-D");
        InOrder order = inOrder(repository, gateway, notifications);
        order.verify(repository).isSoldOut("E1");
        order.verify(gateway).processPayment("C1", 470L);
        order.verify(repository).saveBooking(expected);
        order.verify(notifications).sendConfirmation(expected);
        verifyNoMoreInteractions(repository, gateway, notifications);
    }
}
