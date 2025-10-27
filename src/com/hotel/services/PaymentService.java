package com.hotel.services;

import com.hotel.models.Payment;
import com.hotel.models.Reservation;
import com.hotel.repository.DataRepository;
import com.hotel.utils.IdGenerator;

import java.util.List;
import java.util.Optional;

public class PaymentService {
    private DataRepository<Payment> paymentRepository;
    private ReservationService reservationService;
    
    public PaymentService(ReservationService reservationService) {
        this.reservationService = reservationService;
        this.paymentRepository = new DataRepository<>("data/payments.csv",
            new DataRepository.DataParser<Payment>() {
                @Override
                public Payment fromCSV(String csv) {
                    return Payment.fromCSV(csv);
                }
                
                @Override
                public String toCSV(Payment payment) {
                    return payment.toCSV();
                }
            });
        
        updateIdGenerator();
    }
    
    private void updateIdGenerator() {
        List<Payment> payments = paymentRepository.findAll();
        if (!payments.isEmpty()) {
            int maxId = payments.stream()
                    .map(Payment::getPaymentId)
                    .map(id -> Integer.parseInt(id.substring(1)))
                    .max(Integer::compareTo)
                    .orElse(9000);
            IdGenerator.setPaymentCounter(maxId);
        }
    }
    
    public String processPayment(String reservationId, double amount, String paymentMethod) {
        Optional<Reservation> reservationOpt = reservationService.findReservationById(reservationId);
        
        if (reservationOpt.isEmpty()) {
            throw new IllegalArgumentException("Reservation not found!");
        }
        
        Reservation reservation = reservationOpt.get();
        
        if (amount != reservation.getTotalAmount()) {
            throw new IllegalArgumentException(
                String.format("Payment amount ($%.2f) does not match reservation total ($%.2f)!", 
                             amount, reservation.getTotalAmount()));
        }
        
        String paymentId = IdGenerator.generatePaymentId();
        Payment payment = new Payment(paymentId, reservationId, amount, paymentMethod);
        paymentRepository.save(payment);
        
        return paymentId;
    }
    
    public Optional<Payment> findPaymentById(String paymentId) {
        return paymentRepository.findAll().stream()
                .filter(payment -> payment.getPaymentId().equals(paymentId))
                .findFirst();
    }
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public List<Payment> getPaymentsByReservation(String reservationId) {
        return paymentRepository.findAll().stream()
                .filter(payment -> payment.getReservationId().equals(reservationId))
                .toList();
    }
    
    public double getTotalPaymentsReceived() {
        return paymentRepository.findAll().stream()
                .mapToDouble(Payment::getAmount)
                .sum();
    }
}
