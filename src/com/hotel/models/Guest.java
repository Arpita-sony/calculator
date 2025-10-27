package com.hotel.models;

public class Guest {
    private String guestId;
    private String name;
    private String email;
    private String phone;
    private String address;
    
    public Guest(String guestId, String name, String email, String phone, String address) {
        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }
    
    public String getGuestId() {
        return guestId;
    }
    
    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    @Override
    public String toString() {
        return String.format("Guest ID: %s | Name: %s | Email: %s | Phone: %s | Address: %s",
                guestId, name, email, phone, address);
    }
    
    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s", guestId, name, email, phone, address);
    }
    
    public static Guest fromCSV(String csv) {
        String[] parts = csv.split(",");
        return new Guest(parts[0], parts[1], parts[2], parts[3], parts[4]);
    }
}
