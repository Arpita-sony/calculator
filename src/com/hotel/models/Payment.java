package com.hotel.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment {
    private String paymentId;
    private String reservationId;
    private double amount;
    private LocalDateTime paymentDate;
    private String paymentMethod;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public Payment(String paymentId, String reservationId, double amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.amount = amount;
        this.paymentDate = LocalDateTime.now();
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
    
    public String getReservationId() {
        return reservationId;
    }
    
    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    @Override
    public String toString() {
        return String.format("Payment ID: %s | Reservation: %s | Amount: $%.2f | Date: %s | Method: %s",
                paymentId, reservationId, amount, 
                paymentDate.format(DATE_TIME_FORMATTER), paymentMethod);
    }
    
    public String toCSV() {
        return String.format("%s,%s,%.2f,%s,%s", 
                paymentId, reservationId, amount, 
                paymentDate.format(DATE_TIME_FORMATTER), paymentMethod);
    }
    
    public static Payment fromCSV(String csv) {
        String[] parts = csv.split(",");
        Payment payment = new Payment(parts[0], parts[1], 
                Double.parseDouble(parts[2]), parts[4]);
        payment.setPaymentDate(LocalDateTime.parse(parts[3], DATE_TIME_FORMATTER));
        return payment;
    }
}
