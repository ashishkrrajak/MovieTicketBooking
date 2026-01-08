package movieticketing.models;

import movieticketing.enums.SeatType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Screen {
    private final String screenId;
    private final String name;
    private final int totalRows;
    private final int seatsPerRow;
    private final List<Seat> seats;
    private final boolean is3D;
    private final boolean isDolbyAtmos;

    public Screen(String screenId, String name, int totalRows, int seatsPerRow,
                  boolean is3D, boolean isDolbyAtmos) {
        this.screenId = screenId;
        this.name = name;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
        this.is3D = is3D;
        this.isDolbyAtmos = isDolbyAtmos;
        this.seats = new ArrayList<>();
        initializeSeats();
    }

    private void initializeSeats() {
        for (int row = 1; row <= totalRows; row++) {
            for (int seat = 1; seat <= seatsPerRow; seat++) {
                SeatType type = determineSeatType(row);
                String seatId = screenId + "-R" + row + "S" + seat;
                seats.add(new Seat(seatId, row, seat, type));
            }
        }
    }

    private SeatType determineSeatType(int row) {
        if (row <= 2) return SeatType.REGULAR;
        if (row <= totalRows - 3) return SeatType.PREMIUM;
        if (row <= totalRows - 1) return SeatType.VIP;
        return SeatType.RECLINER;
    }

    public List<Seat> getAvailableSeats() {
        return seats.stream()
                .filter(Seat::isAvailable)
                .collect(Collectors.toList());
    }

    public Seat getSeatById(String seatId) {
        return seats.stream()
                .filter(s -> s.getSeatId().equals(seatId))
                .findFirst()
                .orElse(null);
    }

    public int getTotalCapacity() {
        return totalRows * seatsPerRow;
    }

    // Getters
    public String getScreenId() { return screenId; }
    public String getName() { return name; }
    public int getTotalRows() { return totalRows; }
    public int getSeatsPerRow() { return seatsPerRow; }
    public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }
    public boolean is3D() { return is3D; }
    public boolean isDolbyAtmos() { return isDolbyAtmos; }

    @Override
    public String toString() {
        return name + " (Capacity: " + getTotalCapacity() + ")";
    }
}
