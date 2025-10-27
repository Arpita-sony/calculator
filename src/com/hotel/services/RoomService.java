package com.hotel.services;

import com.hotel.models.Room;
import com.hotel.models.RoomType;
import com.hotel.repository.DataRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RoomService {
    private DataRepository<Room> roomRepository;
    
    public RoomService() {
        this.roomRepository = new DataRepository<>("data/rooms.csv", 
            new DataRepository.DataParser<Room>() {
                @Override
                public Room fromCSV(String csv) {
                    return Room.fromCSV(csv);
                }
                
                @Override
                public String toCSV(Room room) {
                    return room.toCSV();
                }
            });
    }
    
    public void addRoom(String roomNumber, RoomType roomType, String description) {
        if (findRoomByNumber(roomNumber).isPresent()) {
            throw new IllegalArgumentException("Room number already exists!");
        }
        
        Room room = new Room(roomNumber, roomType, description);
        roomRepository.save(room);
    }
    
    public Optional<Room> findRoomByNumber(String roomNumber) {
        return roomRepository.findAll().stream()
                .filter(room -> room.getRoomNumber().equals(roomNumber))
                .findFirst();
    }
    
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
    
    public List<Room> getAvailableRooms() {
        return roomRepository.findAll().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }
    
    public List<Room> getAvailableRoomsByType(RoomType roomType) {
        return roomRepository.findAll().stream()
                .filter(Room::isAvailable)
                .filter(room -> room.getRoomType() == roomType)
                .collect(Collectors.toList());
    }
    
    public void updateRoomAvailability(String roomNumber, boolean isAvailable) {
        List<Room> rooms = roomRepository.findAll();
        boolean updated = false;
        
        for (Room room : rooms) {
            if (room.getRoomNumber().equals(roomNumber)) {
                room.setAvailable(isAvailable);
                updated = true;
                break;
            }
        }
        
        if (updated) {
            roomRepository.saveAll(rooms);
        } else {
            throw new IllegalArgumentException("Room not found!");
        }
    }
    
    public void deleteRoom(String roomNumber) {
        List<Room> rooms = roomRepository.findAll();
        boolean removed = rooms.removeIf(room -> room.getRoomNumber().equals(roomNumber));
        
        if (removed) {
            roomRepository.saveAll(rooms);
        } else {
            throw new IllegalArgumentException("Room not found!");
        }
    }
    
    public long getAvailableRoomCount() {
        return roomRepository.findAll().stream()
                .filter(Room::isAvailable)
                .count();
    }
    
    public long getOccupiedRoomCount() {
        return roomRepository.findAll().stream()
                .filter(room -> !room.isAvailable())
                .count();
    }
}
