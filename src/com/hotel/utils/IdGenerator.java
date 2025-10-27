package com.hotel.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static final AtomicInteger guestCounter = new AtomicInteger(1000);
    private static final AtomicInteger reservationCounter = new AtomicInteger(5000);
    private static final AtomicInteger paymentCounter = new AtomicInteger(9000);
    
    public static String generateGuestId() {
        return "G" + guestCounter.incrementAndGet();
    }
    
    public static String generateReservationId() {
        return "R" + reservationCounter.incrementAndGet();
    }
    
    public static String generatePaymentId() {
        return "P" + paymentCounter.incrementAndGet();
    }
    
    public static void setGuestCounter(int value) {
        guestCounter.set(value);
    }
    
    public static void setReservationCounter(int value) {
        reservationCounter.set(value);
    }
    
    public static void setPaymentCounter(int value) {
        paymentCounter.set(value);
    }
}
