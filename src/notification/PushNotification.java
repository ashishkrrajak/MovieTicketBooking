package movieticketing.notification;

import movieticketing.models.Booking;

public class PushNotification implements NotificationObserver {
    @Override
    public void notify(Booking booking, String message) {
        System.out.println("[PUSH] To User: " + booking.getUser().getUserId());
        System.out.println("Title: Booking Update");
        System.out.println("Body: " + message);
        System.out.println("---");
    }
}
