package booking;

public interface IPaymentGateway {
    /** Returns a nonblank transaction ID or throws PaymentException when payment fails. */
    String processPayment(String customerId, long amountInCents) throws PaymentException;
}
