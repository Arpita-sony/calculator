package com.hotel.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private String reservationId;
    private String guestId;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private ReservationStatus status;
    private double totalAmount;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public Reservation(String reservationId, String guestId, String roomNumber, 
                      LocalDate checkInDate, LocalDate checkOutDate) {
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = ReservationStatus.PENDING;
        this.totalAmount = 0.0;
    }
    
    public String getReservationId() {
        return reservationId;
    }
    
    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }
    
    public String getGuestId() {
        return guestId;
    }
    
    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public LocalDate getCheckInDate() {
        return checkInDate;
    }
    
    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }
    
    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }
    
    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }
    
    public ReservationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
    
    @Override
    public String toString() {
        return String.format("Reservation ID: %s | Guest: %s | Room: %s | Check-in: %s | Check-out: %s | Nights: %d | Status: %s | Total: $%.2f",
                reservationId, guestId, roomNumber, checkInDate, checkOutDate, 
                getNumberOfNights(), status, totalAmount);
    }
    
    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s,%s,%.2f", 
                reservationId, guestId, roomNumber, 
                checkInDate.format(DATE_FORMATTER), 
                checkOutDate.format(DATE_FORMATTER), 
                status, totalAmount);
    }
    
    public static Reservation fromCSV(String csv) {
        String[] parts = csv.split(",");
        Reservation reservation = new Reservation(
                parts[0], parts[1], parts[2],
                LocalDate.parse(parts[3], DATE_FORMATTER),
                LocalDate.parse(parts[4], DATE_FORMATTER)
        );
        reservation.setStatus(ReservationStatus.valueOf(parts[5]));
        reservation.setTotalAmount(Double.parseDouble(parts[6]));
        return reservation;
    }
}
