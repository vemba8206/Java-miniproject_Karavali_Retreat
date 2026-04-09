package com.karavaliretreat.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum BookingStatus { ACTIVE, CHECKED_OUT, CANCELLED }

    private String bookingId;
    private String customerId;
    private int roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BookingStatus status;
    private double totalAmount;
    private String specialRequests;

    public Booking() {}

    public Booking(String bookingId, String customerId, int roomNumber,
                   LocalDate checkInDate, LocalDate checkOutDate, double pricePerNight) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = BookingStatus.ACTIVE;
        long days = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        this.totalAmount = days * pricePerNight;
    }

    public long getNumberOfDays() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    // Getters & Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public String getStatusString() { return status.name(); }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " | Room " + roomNumber + " | Customer " + customerId;
    }
}
