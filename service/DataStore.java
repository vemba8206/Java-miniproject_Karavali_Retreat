package com.karavaliretreat.service; // Updated package

import com.karavaliretreat.model.*; // Updated import

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore {

    // Updated directory name to KaravaliRetreatData
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + "KaravaliRetreatData";
    private static final String ROOMS_FILE = DATA_DIR + File.separator + "rooms.dat";
    private static final String CUSTOMERS_FILE = DATA_DIR + File.separator + "customers.dat";
    private static final String BOOKINGS_FILE = DATA_DIR + File.separator + "bookings.dat";
    private static final String BILLS_FILE = DATA_DIR + File.separator + "bills.dat";

    static {
        new File(DATA_DIR).mkdirs();
    }

    // ─── Generic Save / Load ──────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Load error [" + filePath + "]: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static <T> void saveList(String filePath, List<T> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(list);
        } catch (Exception e) {
            System.err.println("Save error [" + filePath + "]: " + e.getMessage());
        }
    }

    // ─── Rooms ───────────────────────────────────────────────────────────────

    public static List<Room> loadRooms() { return loadList(ROOMS_FILE); }
    public static void saveRooms(List<Room> rooms) { saveList(ROOMS_FILE, rooms); }

    // ─── Customers ───────────────────────────────────────────────────────────

    public static List<Customer> loadCustomers() { return loadList(CUSTOMERS_FILE); }
    public static void saveCustomers(List<Customer> customers) { saveList(CUSTOMERS_FILE, customers); }

    // ─── Bookings ────────────────────────────────────────────────────────────

    public static List<Booking> loadBookings() { return loadList(BOOKINGS_FILE); }
    public static void saveBookings(List<Booking> bookings) { saveList(BOOKINGS_FILE, bookings); }

    // ─── Bills ───────────────────────────────────────────────────────────────

    public static List<Bill> loadBills() { return loadList(BILLS_FILE); }
    public static void saveBills(List<Bill> bills) { saveList(BILLS_FILE, bills); }

    // ─── Bill to Text File ────────────────────────────────────────────────────

    public static void saveBillToTextFile(Bill bill) {
        String path = DATA_DIR + File.separator + "Invoice_" + bill.getBillId() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("╔══════════════════════════════════════════╗");
            pw.println("║            KARAVALI RETREAT              ║"); // Updated branding
            pw.println("║             INVOICE / BILL               ║");
            pw.println("╚══════════════════════════════════════════╝");
            pw.println();
            pw.println("Bill ID     : " + bill.getBillId());
            pw.println("Booking ID  : " + bill.getBookingId());
            pw.println("Generated   : " + bill.getGeneratedAt());
            pw.println("──────────────────────────────────────────");
            pw.println("Guest Name  : " + bill.getCustomerName());
            pw.println("Customer ID : " + bill.getCustomerId());
            pw.println("──────────────────────────────────────────");
            pw.println("Room Number : " + bill.getRoomNumber());
            pw.println("Room Type   : " + bill.getRoomType());
            // Removed $ symbol
            pw.println("Rate/Night  : " + String.format("%.2f", bill.getPricePerNight()));
            pw.println("Nights      : " + bill.getNumberOfDays());
            pw.println("──────────────────────────────────────────");
            pw.println("Room Charges: " + String.format("%.2f", bill.getRoomCharges()));
            pw.println("Tax (12%)   : " + String.format("%.2f (12%%)", bill.getTaxAmount()));
            pw.println("══════════════════════════════════════════");
            pw.println("TOTAL       : " + String.format("%.2f", bill.getTotalAmount()));
            pw.println("══════════════════════════════════════════");
            pw.println();
            pw.println("Thank you for choosing Karavali Retreat!"); // Updated closing
        } catch (IOException e) {
            System.err.println("Could not save bill text: " + e.getMessage());
        }
    }

    public static String getDataDirectory() { return DATA_DIR; }
}