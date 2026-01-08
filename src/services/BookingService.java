package movieticketing.services;

import movieticketing.enums.BookingStatus;
import movieticketing.enums.PaymentMethod;
import movieticketing.models.Booking;
import movieticketing.models.Payment;
import movieticketing.models.Seat;
import movieticketing.models.Show;
import movieticketing.models.User;
import movieticketing.notification.NotificationService;
import movieticketing.payment.PaymentProcessor;
import movieticketing.payment.PaymentProcessorFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class BookingService {
    private static BookingService instance;
    private final Map<String, Booking> bookings;
    private final NotificationService notificationService;
    private final AtomicInteger bookingCounter;

    private BookingService() {
        this.bookings = new ConcurrentHashMap<>();
        this.notificationService = new NotificationService();
        this.bookingCounter = new AtomicInteger(0);
    }

    public static synchronized BookingService getInstance() {
        if (instance == null) {
            instance = new BookingService();
        }
        return instance;
    }

    public Booking createBooking(User user, Show show, List<String> seatIds) {
        // Get seat objects from IDs
        List<Seat> seats = seatIds.stream()
                .map(id -> show.getScreen().getSeatById(id))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (seats.size() != seatIds.size()) {
            System.out.println("Error: Some seats not found.");
            return null;
        }

        // Reserve seats
        if (!show.reserveSeats(seatIds)) {
            System.out.println("Error: Some seats are not available.");
            return null;
        }

        // Create booking
        String bookingId = "BK" + String.format("%06d", bookingCounter.incrementAndGet());
        Booking booking = new Booking(bookingId, user, show, seats);
        bookings.put(bookingId, booking);

        System.out.println("Booking created: " + bookingId + " - Total: Rs." + booking.getTotalAmount());
        return booking;
    }

    public boolean confirmBooking(Booking booking, PaymentMethod paymentMethod) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            System.out.println("Error: Booking is not in pending state.");
            return false;
        }

        // Process payment
        Payment payment = new Payment("PAY-" + System.currentTimeMillis(),
                                     booking.getTotalAmount(), paymentMethod);

        PaymentProcessor processor = PaymentProcessorFactory.getProcessor(paymentMethod);
        boolean paymentSuccess = processor.processPayment(payment);

        if (paymentSuccess) {
            booking.confirm(payment);
            booking.getUser().addBooking(booking);
            notificationService.sendBookingConfirmation(booking);
            System.out.println("Booking confirmed: " + booking.getBookingId());
            return true;
        } else {
            booking.expire();
            bookings.remove(booking.getBookingId());
            System.out.println("Payment failed. Booking cancelled.");
            return false;
        }
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            System.out.println("Booking not found: " + bookingId);
            return false;
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            System.out.println("Cannot cancel: Booking is not confirmed.");
            return false;
        }

        // Process refund
        Payment payment = booking.getPayment();
        PaymentProcessor processor = PaymentProcessorFactory.getProcessor(payment.getMethod());
        processor.refundPayment(payment);

        booking.cancel();
        notificationService.sendCancellationNotification(booking);
        System.out.println("Booking cancelled: " + bookingId);
        return true;
    }

    public Booking getBooking(String bookingId) {
        return bookings.get(bookingId);
    }
}
