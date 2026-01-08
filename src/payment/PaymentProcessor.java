package movieticketing.payment;

import movieticketing.models.Payment;

public interface PaymentProcessor {
    boolean processPayment(Payment payment);
    boolean refundPayment(Payment payment);
}
