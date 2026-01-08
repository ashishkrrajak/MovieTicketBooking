package movieticketing.models;

import movieticketing.enums.SeatStatus;
import movieticketing.enums.SeatType;

public class Seat {
    private final String seatId;
    private final int rowNumber;
    private final int seatNumber;
    private final SeatType type;
    private SeatStatus status;

    public Seat(String seatId, int rowNumber, int seatNumber, SeatType type) {
        this.seatId = seatId;
        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }

    public synchronized boolean reserve() {
        if (status == SeatStatus.AVAILABLE) {
            status = SeatStatus.RESERVED;
            return true;
        }
        return false;
    }

    public synchronized boolean book() {
        if (status == SeatStatus.RESERVED) {
            status = SeatStatus.BOOKED;
            return true;
        }
        return false;
    }

    public synchronized void release() {
        if (status != SeatStatus.BLOCKED) {
            status = SeatStatus.AVAILABLE;
        }
    }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    // Getters
    public String getSeatId() { return seatId; }
    public int getRowNumber() { return rowNumber; }
    public int getSeatNumber() { return seatNumber; }
    public SeatType getType() { return type; }
    public SeatStatus getStatus() { return status; }

    @Override
    public String toString() {
        return "Row" + rowNumber + "-Seat" + seatNumber + " (" + type + ")";
    }
}
