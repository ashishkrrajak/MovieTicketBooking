package movieticketing.models;

import movieticketing.enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Booking {
    private final String bookingId;
    private final User user;
    private final Show show;
    private final List<Seat> seats;
    private final LocalDateTime bookingTime;
    private BookingStatus status;
    private Payment payment;
    private double totalAmount;

    public Booking(String bookingId, User user, Show show, List<Seat> seats) {
        this.bookingId = bookingId;
        this.user = user;
        this.show = show;
        this.seats = new ArrayList<>(seats);
        this.bookingTime = LocalDateTime.now();
        this.status = BookingStatus.PENDING;
        this.totalAmount = calculateTotalAmount();
    }

    private double calculateTotalAmount() {
        return seats.stream()
                .mapToDouble(show::calculatePrice)
                .sum();
    }

    public void confirm(Payment payment) {
        this.payment = payment;
        this.status = BookingStatus.CONFIRMED;
        show.confirmSeats(seats.stream().map(Seat::getSeatId).collect(Collectors.toList()));
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
        show.releaseSeats(seats.stream().map(Seat::getSeatId).collect(Collectors.toList()));
    }

    public void expire() {
        this.status = BookingStatus.EXPIRED;
        show.releaseSeats(seats.stream().map(Seat::getSeatId).collect(Collectors.toList()));
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public User getUser() { return user; }
    public Show getShow() { return show; }
    public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public BookingStatus getStatus() { return status; }
    public Payment getPayment() { return payment; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return "Booking " + bookingId + ": " + show.getMovie().getTitle() +
               " - " + seats.size() + " seat(s) - Rs." + totalAmount;
    }
}
