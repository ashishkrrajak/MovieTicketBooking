package movieticketing.payment;

import movieticketing.enums.PaymentStatus;
import movieticketing.models.Payment;

public class CreditCardPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing Credit Card payment of Rs." + payment.getAmount());
        // Simulate payment processing
        payment.setTransactionId("CC-" + System.currentTimeMillis());
        payment.setStatus(PaymentStatus.COMPLETED);
        System.out.println("Credit Card payment successful. Transaction ID: " + payment.getTransactionId());
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        System.out.println("Processing Credit Card refund of Rs." + payment.getAmount());
        payment.setStatus(PaymentStatus.REFUNDED);
        return true;
    }
}
