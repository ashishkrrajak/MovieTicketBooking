package movieticketing.payment;

import movieticketing.enums.PaymentStatus;
import movieticketing.models.Payment;

public class UPIPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing UPI payment of Rs." + payment.getAmount());
        payment.setTransactionId("UPI-" + System.currentTimeMillis());
        payment.setStatus(PaymentStatus.COMPLETED);
        System.out.println("UPI payment successful. Transaction ID: " + payment.getTransactionId());
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        System.out.println("Processing UPI refund of Rs." + payment.getAmount());
        payment.setStatus(PaymentStatus.REFUNDED);
        return true;
    }
}
