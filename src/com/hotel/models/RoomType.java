package com.hotel.models;

public enum RoomType {
    SINGLE(1, 1000.0),
    DOUBLE(2, 1500.0),
    SUITE(4, 3000.0);
    
    private final int capacity;
    private final double basePrice;
    
    RoomType(int capacity, double basePrice) {
        this.capacity = capacity;
        this.basePrice = basePrice;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public double getBasePrice() {
        return basePrice;
    }
}
