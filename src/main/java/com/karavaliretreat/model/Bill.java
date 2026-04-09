package com.karavaliretreat.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    private String billId;
    private String bookingId;
    private String customerId;
    private String customerName;
    private int roomNumber;
    private String roomType;
    private double pricePerNight;
    private long numberOfDays;
    private double roomCharges;
    private double taxRate;
    private double taxAmount;
    private double totalAmount;
    private LocalDateTime generatedAt;
    private boolean paid;

    public Bill() {}

    public Bill(String billId, Booking booking, Customer customer, Room room) {
        this.billId = billId;
        this.bookingId = booking.getBookingId();
        this.customerId = customer.getCustomerId();
        this.customerName = customer.getName();
        this.roomNumber = room.getRoomNumber();
        this.roomType = room.getType().name();
        this.pricePerNight = room.getPricePerNight();
        this.numberOfDays = booking.getNumberOfDays();
        this.roomCharges = pricePerNight * numberOfDays;
        this.taxRate = 0.12;
        this.taxAmount = roomCharges * taxRate;
        this.totalAmount = roomCharges + taxAmount;
        this.generatedAt = LocalDateTime.now();
        this.paid = false;
    }

    // Getters & Setters
    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public long getNumberOfDays() { return numberOfDays; }
    public double getRoomCharges() { return roomCharges; }
    public double getTaxRate() { return taxRate; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public void setNumberOfDays(long numberOfDays) { this.numberOfDays = numberOfDays; }
    public void setRoomCharges(double roomCharges) { this.roomCharges = roomCharges; }
    public void setTaxRate(double taxRate) { this.taxRate = taxRate; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
