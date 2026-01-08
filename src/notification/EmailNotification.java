package movieticketing.notification;

import movieticketing.models.Booking;

public class EmailNotification implements NotificationObserver {
    @Override
    public void notify(Booking booking, String message) {
        System.out.println("[EMAIL] To: " + booking.getUser().getEmail());
        System.out.println("Subject: Movie Booking Confirmation - " + booking.getBookingId());
        System.out.println("Message: " + message);
        System.out.println("---");
    }
}
