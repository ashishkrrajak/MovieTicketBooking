package movieticketing.models;

import movieticketing.enums.SeatStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Show {
    private final String showId;
    private final Movie movie;
    private final Screen screen;
    private final Theater theater;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Map<String, SeatStatus> seatStatusMap;
    private final double priceMultiplier; // For peak hours, weekends, etc.

    public Show(String showId, Movie movie, Screen screen, Theater theater,
                LocalDateTime startTime, double priceMultiplier) {
        this.showId = showId;
        this.movie = movie;
        this.screen = screen;
        this.theater = theater;
        this.startTime = startTime;
        this.endTime = startTime.plusMinutes(movie.getDurationMinutes());
        this.priceMultiplier = priceMultiplier;
        this.seatStatusMap = new ConcurrentHashMap<>();

        // Initialize seat status for this show
        for (Seat seat : screen.getSeats()) {
            seatStatusMap.put(seat.getSeatId(), SeatStatus.AVAILABLE);
        }
    }

    public synchronized List<Seat> getAvailableSeats() {
        return screen.getSeats().stream()
                .filter(seat -> seatStatusMap.get(seat.getSeatId()) == SeatStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    public synchronized boolean reserveSeats(List<String> seatIds) {
        // Check if all seats are available
        for (String seatId : seatIds) {
            if (seatStatusMap.get(seatId) != SeatStatus.AVAILABLE) {
                return false;
            }
        }
        // Reserve all seats
        for (String seatId : seatIds) {
            seatStatusMap.put(seatId, SeatStatus.RESERVED);
        }
        return true;
    }

    public synchronized boolean confirmSeats(List<String> seatIds) {
        for (String seatId : seatIds) {
            if (seatStatusMap.get(seatId) != SeatStatus.RESERVED) {
                return false;
            }
        }
        for (String seatId : seatIds) {
            seatStatusMap.put(seatId, SeatStatus.BOOKED);
        }
        return true;
    }

    public synchronized void releaseSeats(List<String> seatIds) {
        for (String seatId : seatIds) {
            seatStatusMap.put(seatId, SeatStatus.AVAILABLE);
        }
    }

    public double calculatePrice(Seat seat) {
        double basePrice = seat.getType().getBasePrice();
        double finalPrice = basePrice * priceMultiplier;

        // Add surcharge for 3D and Dolby Atmos
        if (screen.is3D()) finalPrice += 50;
        if (screen.isDolbyAtmos()) finalPrice += 30;

        return finalPrice;
    }

    // Getters
    public String getShowId() { return showId; }
    public Movie getMovie() { return movie; }
    public Screen getScreen() { return screen; }
    public Theater getTheater() { return theater; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public double getPriceMultiplier() { return priceMultiplier; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        return movie.getTitle() + " at " + theater.getName() + " - " +
               screen.getName() + " (" + startTime.format(formatter) + ")";
    }
}
