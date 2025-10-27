package com.hotel.services;

import com.hotel.models.Guest;
import com.hotel.repository.DataRepository;
import com.hotel.utils.IdGenerator;

import java.util.List;
import java.util.Optional;

public class GuestService {
    private DataRepository<Guest> guestRepository;
    
    public GuestService() {
        this.guestRepository = new DataRepository<>("data/guests.csv",
            new DataRepository.DataParser<Guest>() {
                @Override
                public Guest fromCSV(String csv) {
                    return Guest.fromCSV(csv);
                }
                
                @Override
                public String toCSV(Guest guest) {
                    return guest.toCSV();
                }
            });
        
        updateIdGenerator();
    }
    
    private void updateIdGenerator() {
        List<Guest> guests = guestRepository.findAll();
        if (!guests.isEmpty()) {
            int maxId = guests.stream()
                    .map(Guest::getGuestId)
                    .map(id -> Integer.parseInt(id.substring(1)))
                    .max(Integer::compareTo)
                    .orElse(1000);
            IdGenerator.setGuestCounter(maxId);
        }
    }
    
    public String registerGuest(String name, String email, String phone, String address) {
        String guestId = IdGenerator.generateGuestId();
        Guest guest = new Guest(guestId, name, email, phone, address);
        guestRepository.save(guest);
        return guestId;
    }
    
    public Optional<Guest> findGuestById(String guestId) {
        return guestRepository.findAll().stream()
                .filter(guest -> guest.getGuestId().equals(guestId))
                .findFirst();
    }
    
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }
    
    public List<Guest> searchGuestsByName(String name) {
        return guestRepository.findAll().stream()
                .filter(guest -> guest.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }
    
    public void updateGuest(String guestId, String name, String email, String phone, String address) {
        List<Guest> guests = guestRepository.findAll();
        boolean updated = false;
        
        for (Guest guest : guests) {
            if (guest.getGuestId().equals(guestId)) {
                guest.setName(name);
                guest.setEmail(email);
                guest.setPhone(phone);
                guest.setAddress(address);
                updated = true;
                break;
            }
        }
        
        if (updated) {
            guestRepository.saveAll(guests);
        } else {
            throw new IllegalArgumentException("Guest not found!");
        }
    }
}
