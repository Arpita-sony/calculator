package com.hotel.services;

import com.hotel.models.Reservation;
import com.hotel.models.ReservationStatus;
import com.hotel.models.Room;
import com.hotel.repository.DataRepository;
import com.hotel.utils.IdGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReservationService {
    private DataRepository<Reservation> reservationRepository;
    private RoomService roomService;
    
    public ReservationService(RoomService roomService) {
        this.roomService = roomService;
        this.reservationRepository = new DataRepository<>("data/reservations.csv",
            new DataRepository.DataParser<Reservation>() {
                @Override
                public Reservation fromCSV(String csv) {
                    return Reservation.fromCSV(csv);
                }
                
                @Override
                public String toCSV(Reservation reservation) {
                    return reservation.toCSV();
                }
            });
        
        updateIdGenerator();
    }
    
    private void updateIdGenerator() {
        List<Reservation> reservations = reservationRepository.findAll();
        if (!reservations.isEmpty()) {
            int maxId = reservations.stream()
                    .map(Reservation::getReservationId)
                    .map(id -> Integer.parseInt(id.substring(1)))
                    .max(Integer::compareTo)
                    .orElse(5000);
            IdGenerator.setReservationCounter(maxId);
        }
    }
    
    public String createReservation(String guestId, String roomNumber, 
                                   LocalDate checkInDate, LocalDate checkOutDate) {
        Optional<Room> roomOpt = roomService.findRoomByNumber(roomNumber);
        
        if (roomOpt.isEmpty()) {
            throw new IllegalArgumentException("Room not found!");
        }
        
        Room room = roomOpt.get();
        
        if (!room.isAvailable()) {
            throw new IllegalArgumentException("Room is not available!");
        }
        
        if (checkOutDate.isBefore(checkInDate) || checkOutDate.isEqual(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date!");
        }
        
        String reservationId = IdGenerator.generateReservationId();
        Reservation reservation = new Reservation(reservationId, guestId, roomNumber, 
                                                  checkInDate, checkOutDate);
        
        long nights = reservation.getNumberOfNights();
        double totalAmount = nights * room.getPrice();
        reservation.setTotalAmount(totalAmount);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        reservationRepository.save(reservation);
        roomService.updateRoomAvailability(roomNumber, false);
        
        return reservationId;
    }
    
    public Optional<Reservation> findReservationById(String reservationId) {
        return reservationRepository.findAll().stream()
                .filter(res -> res.getReservationId().equals(reservationId))
                .findFirst();
    }
    
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    public List<Reservation> getReservationsByGuest(String guestId) {
        return reservationRepository.findAll().stream()
                .filter(res -> res.getGuestId().equals(guestId))
                .collect(Collectors.toList());
    }
    
    public List<Reservation> getActiveReservations() {
        return reservationRepository.findAll().stream()
                .filter(res -> res.getStatus() == ReservationStatus.CONFIRMED || 
                              res.getStatus() == ReservationStatus.CHECKED_IN)
                .collect(Collectors.toList());
    }
    
    public void checkIn(String reservationId) {
        List<Reservation> reservations = reservationRepository.findAll();
        boolean updated = false;
        
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equals(reservationId)) {
                if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
                    throw new IllegalStateException("Reservation must be in CONFIRMED status to check in!");
                }
                reservation.setStatus(ReservationStatus.CHECKED_IN);
                updated = true;
                break;
            }
        }
        
        if (updated) {
            reservationRepository.saveAll(reservations);
        } else {
            throw new IllegalArgumentException("Reservation not found!");
        }
    }
    
    public void checkOut(String reservationId) {
        List<Reservation> reservations = reservationRepository.findAll();
        boolean updated = false;
        String roomNumber = null;
        
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equals(reservationId)) {
                if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
                    throw new IllegalStateException("Reservation must be in CHECKED_IN status to check out!");
                }
                reservation.setStatus(ReservationStatus.CHECKED_OUT);
                roomNumber = reservation.getRoomNumber();
                updated = true;
                break;
            }
        }
        
        if (updated) {
            reservationRepository.saveAll(reservations);
            if (roomNumber != null) {
                roomService.updateRoomAvailability(roomNumber, true);
            }
        } else {
            throw new IllegalArgumentException("Reservation not found!");
        }
    }
    
    public void cancelReservation(String reservationId) {
        List<Reservation> reservations = reservationRepository.findAll();
        boolean updated = false;
        String roomNumber = null;
        
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equals(reservationId)) {
                if (reservation.getStatus() == ReservationStatus.CHECKED_OUT) {
                    throw new IllegalStateException("Cannot cancel a checked-out reservation!");
                }
                reservation.setStatus(ReservationStatus.CANCELLED);
                roomNumber = reservation.getRoomNumber();
                updated = true;
                break;
            }
        }
        
        if (updated) {
            reservationRepository.saveAll(reservations);
            if (roomNumber != null) {
                roomService.updateRoomAvailability(roomNumber, true);
            }
        } else {
            throw new IllegalArgumentException("Reservation not found!");
        }
    }
    
    public double getTotalRevenue() {
        return reservationRepository.findAll().stream()
                .filter(res -> res.getStatus() == ReservationStatus.CHECKED_OUT)
                .mapToDouble(Reservation::getTotalAmount)
                .sum();
    }
}
