package movieticketing.notification;

import movieticketing.models.Booking;

public class SMSNotification implements NotificationObserver {
    @Override
    public void notify(Booking booking, String message) {
        System.out.println("[SMS] To: " + booking.getUser().getPhone());
        System.out.println("Message: " + message);
        System.out.println("---");
    }
}
