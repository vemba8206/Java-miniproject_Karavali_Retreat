package com.karavaliretreat.service;

import com.karavaliretreat.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HotelService {

    private static HotelService instance;

    private List<Room> rooms;
    private List<Customer> customers;
    private List<Booking> bookings;
    private List<Bill> bills;

    private int roomCounter = 100;
    private int customerCounter = 1000;
    private int bookingCounter = 5000;
    private int billCounter = 9000;

    private HotelService() {
        rooms = DataStore.loadRooms();
        customers = DataStore.loadCustomers();
        bookings = DataStore.loadBookings();
        bills = DataStore.loadBills();

        if (rooms.isEmpty()) seedDefaultRooms();

        // Sync counters
        rooms.stream().mapToInt(Room::getRoomNumber).max().ifPresent(v -> roomCounter = v);
        customers.stream().mapToInt(c -> extractInt(c.getCustomerId(), "C")).max().ifPresent(v -> customerCounter = v);
        bookings.stream().mapToInt(b -> extractInt(b.getBookingId(), "B")).max().ifPresent(v -> bookingCounter = v);
        bills.stream().mapToInt(b -> extractInt(b.getBillId(), "INV")).max().ifPresent(v -> billCounter = v);
    }

    public static HotelService getInstance() {
        if (instance == null) instance = new HotelService();
        return instance;
    }

    private int extractInt(String id, String prefix) {
        try { return Integer.parseInt(id.replace(prefix, "")); } catch (Exception e) { return 0; }
    }

    private void seedDefaultRooms() {
        addRoom(new Room(101, Room.RoomType.SINGLE, 950.00));
        addRoom(new Room(102, Room.RoomType.SINGLE, 950.00));
        addRoom(new Room(103, Room.RoomType.SINGLE, 1100.00));
        addRoom(new Room(201, Room.RoomType.DELUXE, 1850.00));
        addRoom(new Room(202, Room.RoomType.DELUXE, 1850.00));
        addRoom(new Room(203, Room.RoomType.DELUXE, 2100.00));
        addRoom(new Room(301, Room.RoomType.SUITE, 3500.00));
        addRoom(new Room(302, Room.RoomType.SUITE, 3800.00));
        addRoom(new Room(303, Room.RoomType.SUITE, 4200.00));
    }

    // ─── ROOM OPERATIONS ─────────────────────────────────────────────────────

   /*  public void addRoom(Room room) {
        rooms.add(room);
        DataStore.saveRooms(rooms);
    }
*/
public boolean addRoom(Room room) {
    boolean exists = rooms.stream()
        .anyMatch(r -> r.getRoomNumber() == room.getRoomNumber());

    if (exists) {
        return false; // duplicate
    }

    rooms.add(room);
    DataStore.saveRooms(rooms);
    return true;
}


    public boolean updateRoom(Room updated) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getRoomNumber() == updated.getRoomNumber()) {
                rooms.set(i, updated);
                DataStore.saveRooms(rooms);
                return true;
            }
        }
        return false;
    }

    public boolean deleteRoom(int roomNumber) {
        boolean active = bookings.stream()
            .anyMatch(b -> b.getRoomNumber() == roomNumber && b.getStatus() == Booking.BookingStatus.ACTIVE);
        if (active) return false;
        rooms.removeIf(r -> r.getRoomNumber() == roomNumber);
        DataStore.saveRooms(rooms);
        return true;
    }

    public List<Room> getAllRooms() { return new ArrayList<>(rooms); }

    public Optional<Room> getRoomByNumber(int number) {
        return rooms.stream().filter(r -> r.getRoomNumber() == number).findFirst();
    }

    public List<Room> getAvailableRooms() {
        return rooms.stream().filter(Room::isAvailable).collect(Collectors.toList());
    }

    public List<Room> searchRooms(String query) {
        String q = query.toLowerCase();
        return rooms.stream().filter(r ->
            String.valueOf(r.getRoomNumber()).contains(q) ||
            r.getType().name().toLowerCase().contains(q) ||
            r.getStatusString().toLowerCase().contains(q)
        ).collect(Collectors.toList());
    }

    public List<Room> sortRoomsByPrice() {
        return rooms.stream().sorted(Comparator.comparingDouble(Room::getPricePerNight)).collect(Collectors.toList());
    }

    public List<Room> sortRoomsByNumber() {
        return rooms.stream().sorted(Comparator.comparingInt(Room::getRoomNumber)).collect(Collectors.toList());
    }

    public int generateRoomNumber() { return ++roomCounter; }

    // ─── CUSTOMER OPERATIONS ──────────────────────────────────────────────────

    public Customer addCustomer(String name, String email, String phone, String address, String idProof) {
        String id = "C" + (++customerCounter);
        Customer c = new Customer(id, name, email, phone, address, idProof);
        customers.add(c);
        DataStore.saveCustomers(customers);
        return c;
    }

    public boolean updateCustomer(Customer updated) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getCustomerId().equals(updated.getCustomerId())) {
                customers.set(i, updated);
                DataStore.saveCustomers(customers);
                return true;
            }
        }
        return false;
    }

    public boolean deleteCustomer(String customerId) {
        boolean active = bookings.stream()
            .anyMatch(b -> b.getCustomerId().equals(customerId) && b.getStatus() == Booking.BookingStatus.ACTIVE);
        if (active) return false;
        customers.removeIf(c -> c.getCustomerId().equals(customerId));
        DataStore.saveCustomers(customers);
        return true;
    }

    public List<Customer> getAllCustomers() { return new ArrayList<>(customers); }

    public Optional<Customer> getCustomerById(String id) {
        return customers.stream().filter(c -> c.getCustomerId().equals(id)).findFirst();
    }

    public List<Customer> searchCustomers(String query) {
        String q = query.toLowerCase();
        return customers.stream().filter(c ->
            c.getName().toLowerCase().contains(q) ||
            c.getCustomerId().toLowerCase().contains(q) ||
            c.getEmail().toLowerCase().contains(q) ||
            c.getPhone().contains(q)
        ).collect(Collectors.toList());
    }

    // ─── BOOKING OPERATIONS ───────────────────────────────────────────────────

    public Booking createBooking(String customerId, int roomNumber, LocalDate checkIn, LocalDate checkOut, String notes)
            throws Exception {
        Room room = getRoomByNumber(roomNumber)
            .orElseThrow(() -> new Exception("Room " + roomNumber + " not found."));
        if (!room.isAvailable())
            throw new Exception("Room " + roomNumber + " is already occupied.");
        if (!checkOut.isAfter(checkIn))
            throw new Exception("Check-out date must be after check-in date.");

        getCustomerById(customerId)
            .orElseThrow(() -> new Exception("Customer " + customerId + " not found."));

        String id = "B" + (++bookingCounter);
        Booking booking = new Booking(id, customerId, roomNumber, checkIn, checkOut, room.getPricePerNight());
        booking.setSpecialRequests(notes);
        bookings.add(booking);

        room.setStatus(Room.RoomStatus.OCCUPIED);
        DataStore.saveBookings(bookings);
        DataStore.saveRooms(rooms);
        return booking;
    }

    public Bill checkOut(String bookingId) throws Exception {
        Booking booking = bookings.stream()
            .filter(b -> b.getBookingId().equals(bookingId))
            .findFirst()
            .orElseThrow(() -> new Exception("Booking " + bookingId + " not found."));

        if (booking.getStatus() != Booking.BookingStatus.ACTIVE)
            throw new Exception("Booking is not active.");

        Customer customer = getCustomerById(booking.getCustomerId())
            .orElseThrow(() -> new Exception("Customer not found."));
        Room room = getRoomByNumber(booking.getRoomNumber())
            .orElseThrow(() -> new Exception("Room not found."));

        booking.setStatus(Booking.BookingStatus.CHECKED_OUT);
        room.setStatus(Room.RoomStatus.AVAILABLE);

        String billId = "INV" + (++billCounter);
        Bill bill = new Bill(billId, booking, customer, room);
        bills.add(bill);

        DataStore.saveBookings(bookings);
        DataStore.saveRooms(rooms);
        DataStore.saveBills(bills);
        return bill;
    }

    public boolean cancelBooking(String bookingId) {
        Optional<Booking> opt = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst();
        if (opt.isEmpty() || opt.get().getStatus() != Booking.BookingStatus.ACTIVE) return false;
        Booking booking = opt.get();
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        getRoomByNumber(booking.getRoomNumber()).ifPresent(r -> r.setStatus(Room.RoomStatus.AVAILABLE));
        DataStore.saveBookings(bookings);
        DataStore.saveRooms(rooms);
        return true;
    }

    public List<Booking> getAllBookings() { return new ArrayList<>(bookings); }

    public List<Booking> getActiveBookings() {
        return bookings.stream().filter(b -> b.getStatus() == Booking.BookingStatus.ACTIVE).collect(Collectors.toList());
    }

    public List<Bill> getAllBills() { return new ArrayList<>(bills); }

    // ─── DASHBOARD STATS ──────────────────────────────────────────────────────

    public int getTotalRooms() { return rooms.size(); }
    public long getAvailableRoomsCount() { return rooms.stream().filter(Room::isAvailable).count(); }
    public long getOccupiedRoomsCount() { return rooms.stream().filter(r -> !r.isAvailable()).count(); }
    public int getTotalCustomers() { return customers.size(); }
    public int getActiveBookingsCount() { return (int) bookings.stream().filter(b -> b.getStatus() == Booking.BookingStatus.ACTIVE).count(); }

    public double getTotalRevenue() {
        return bills.stream().mapToDouble(Bill::getTotalAmount).sum();
    }

    public double getMonthlyRevenue() {
        LocalDate now = LocalDate.now();
        return bills.stream()
            .filter(b -> b.getGeneratedAt().getMonth() == now.getMonth()
                      && b.getGeneratedAt().getYear() == now.getYear())
            .mapToDouble(Bill::getTotalAmount)
            .sum();
    }
}
