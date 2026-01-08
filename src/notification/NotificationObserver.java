package movieticketing.notification;

import movieticketing.models.Booking;

public interface NotificationObserver {
    void notify(Booking booking, String message);
}
