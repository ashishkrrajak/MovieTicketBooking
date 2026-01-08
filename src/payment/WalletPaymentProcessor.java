package movieticketing.payment;

import movieticketing.enums.PaymentStatus;
import movieticketing.models.Payment;

public class WalletPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing Wallet payment of Rs." + payment.getAmount());
        payment.setTransactionId("WAL-" + System.currentTimeMillis());
        payment.setStatus(PaymentStatus.COMPLETED);
        System.out.println("Wallet payment successful. Transaction ID: " + payment.getTransactionId());
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        System.out.println("Processing Wallet refund of Rs." + payment.getAmount());
        payment.setStatus(PaymentStatus.REFUNDED);
        return true;
    }
}
