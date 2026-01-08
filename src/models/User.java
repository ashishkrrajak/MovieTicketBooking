package movieticketing.models;

import movieticketing.enums.NotificationType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {
    private final String userId;
    private final String name;
    private final String email;
    private final String phone;
    private final List<NotificationType> notificationPreferences;
    private final List<Booking> bookingHistory;

    public User(String userId, String name, String email, String phone) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.notificationPreferences = new ArrayList<>();
        this.notificationPreferences.add(NotificationType.EMAIL);
        this.bookingHistory = new ArrayList<>();
    }

    public void addNotificationPreference(NotificationType type) {
        if (!notificationPreferences.contains(type)) {
            notificationPreferences.add(type);
        }
    }

    public void addBooking(Booking booking) {
        bookingHistory.add(booking);
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<NotificationType> getNotificationPreferences() {
        return Collections.unmodifiableList(notificationPreferences);
    }
    public List<Booking> getBookingHistory() {
        return Collections.unmodifiableList(bookingHistory);
    }
}
