package movieticketing.payment;

import movieticketing.enums.PaymentMethod;

import java.util.HashMap;
import java.util.Map;

public class PaymentProcessorFactory {
    private static final Map<PaymentMethod, PaymentProcessor> processors = new HashMap<>();

    static {
        processors.put(PaymentMethod.CREDIT_CARD, new CreditCardPaymentProcessor());
        processors.put(PaymentMethod.DEBIT_CARD, new DebitCardPaymentProcessor());
        processors.put(PaymentMethod.UPI, new UPIPaymentProcessor());
        processors.put(PaymentMethod.WALLET, new WalletPaymentProcessor());
    }

    public static PaymentProcessor getProcessor(PaymentMethod method) {
        PaymentProcessor processor = processors.get(method);
        if (processor == null) {
            throw new IllegalArgumentException("No processor available for: " + method);
        }
        return processor;
    }
}
