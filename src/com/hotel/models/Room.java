package com.hotel.models;

public class Room {
    private String roomNumber;
    private RoomType roomType;
    private boolean isAvailable;
    private String description;
    
    public Room(String roomNumber, RoomType roomType, String description) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.description = description;
        this.isAvailable = true;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public RoomType getRoomType() {
        return roomType;
    }
    
    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public double getPrice() {
        return roomType.getBasePrice();
    }
    
    @Override
    public String toString() {
        return String.format("Room %s [%s] - $%.2f/night - %s - %s",
                roomNumber, roomType, getPrice(), 
                isAvailable ? "Available" : "Occupied", description);
    }
    
    public String toCSV() {
        return String.format("%s,%s,%b,%s", roomNumber, roomType, isAvailable, description);
    }
    
    public static Room fromCSV(String csv) {
        String[] parts = csv.split(",");
        Room room = new Room(parts[0], RoomType.valueOf(parts[1]), parts[3]);
        room.setAvailable(Boolean.parseBoolean(parts[2]));
        return room;
    }
}
