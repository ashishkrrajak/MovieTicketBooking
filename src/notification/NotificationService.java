package movieticketing.notification;

import movieticketing.enums.NotificationType;
import movieticketing.models.Booking;
import movieticketing.models.Seat;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class NotificationService {
    private final Map<NotificationType, NotificationObserver> observers;

    public NotificationService() {
        this.observers = new HashMap<>();
        observers.put(NotificationType.EMAIL, new EmailNotification());
        observers.put(NotificationType.SMS, new SMSNotification());
        observers.put(NotificationType.PUSH_NOTIFICATION, new PushNotification());
    }

    public void sendBookingConfirmation(Booking booking) {
        String message = buildConfirmationMessage(booking);
        for (NotificationType type : booking.getUser().getNotificationPreferences()) {
            NotificationObserver observer = observers.get(type);
            if (observer != null) {
                observer.notify(booking, message);
            }
        }
    }

    public void sendCancellationNotification(Booking booking) {
        String message = "Your booking " + booking.getBookingId() + " has been cancelled. " +
                        "Refund of Rs." + booking.getTotalAmount() + " will be processed within 5-7 business days.";
        for (NotificationType type : booking.getUser().getNotificationPreferences()) {
            NotificationObserver observer = observers.get(type);
            if (observer != null) {
                observer.notify(booking, message);
            }
        }
    }

    private String buildConfirmationMessage(Booking booking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");
        StringBuilder sb = new StringBuilder();
        sb.append("Booking Confirmed!\n");
        sb.append("Booking ID: ").append(booking.getBookingId()).append("\n");
        sb.append("Movie: ").append(booking.getShow().getMovie().getTitle()).append("\n");
        sb.append("Theater: ").append(booking.getShow().getTheater().getName()).append("\n");
        sb.append("Screen: ").append(booking.getShow().getScreen().getName()).append("\n");
        sb.append("Date & Time: ").append(booking.getShow().getStartTime().format(formatter)).append("\n");
        sb.append("Seats: ");
        for (Seat seat : booking.getSeats()) {
            sb.append(seat.toString()).append(", ");
        }
        sb.append("\n");
        sb.append("Total Amount: Rs.").append(booking.getTotalAmount());
        return sb.toString();
    }
}
