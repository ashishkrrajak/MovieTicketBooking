package movieticketing.payment;

import movieticketing.enums.PaymentStatus;
import movieticketing.models.Payment;

public class DebitCardPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing Debit Card payment of Rs." + payment.getAmount());
        payment.setTransactionId("DC-" + System.currentTimeMillis());
        payment.setStatus(PaymentStatus.COMPLETED);
        System.out.println("Debit Card payment successful. Transaction ID: " + payment.getTransactionId());
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        System.out.println("Processing Debit Card refund of Rs." + payment.getAmount());
        payment.setStatus(PaymentStatus.REFUNDED);
        return true;
    }
}
