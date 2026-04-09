package com.karavaliretreat.model;

import java.io.Serializable;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum RoomType { SINGLE, DELUXE, SUITE }
    public enum RoomStatus { AVAILABLE, OCCUPIED }

    private int roomNumber;
    private RoomType type;
    private double pricePerNight;
    private RoomStatus status;
    private String description;

    public Room() {}

    public Room(int roomNumber, RoomType type, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = RoomStatus.AVAILABLE;
        this.description = generateDescription(type);
    }

    private String generateDescription(RoomType type) {
        return switch (type) {
            case SINGLE -> "Cozy single room with city view";
            case DELUXE -> "Spacious deluxe room with premium amenities";
            case SUITE -> "Luxurious suite with panoramic views";
        };
    }

    // Getters & Setters
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public RoomType getType() { return type; }
    public void setType(RoomType type) { this.type = type; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isAvailable() { return status == RoomStatus.AVAILABLE; }

    public String getStatusString() { return status.name(); }
    public String getTypeString() { return type.name(); }

    @Override
    public String toString() {
        return "Room #" + roomNumber + " [" + type + "] - $" + pricePerNight + "/night - " + status;
    }
}
