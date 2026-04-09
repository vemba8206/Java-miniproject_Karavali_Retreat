package com.karavaliretreat.controller;

import com.karavaliretreat.service.HotelService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private TabPane mainTabPane;
    @FXML
    private Tab dashboardTab;
    // ADD THESE TAB DECLARATIONS (Ensure these IDs match your FXML exactly)
    @FXML
    private Tab bookingTab;
    @FXML
    private Tab guestTab;
    @FXML
    private Tab roomTab;
    @FXML
    private Tab billingTab;

    // ADD THESE CONTROLLER DECLARATIONS
    @FXML
    private BookingController bookingController;
    @FXML
    private CustomerController customerController;
    @FXML
    private RoomController roomController;
    @FXML
    private BillingController billingController;

    // Dashboard stat labels
    @FXML
    private Label totalRoomsLabel;
    @FXML
    private Label availableRoomsLabel;
    @FXML
    private Label occupiedRoomsLabel;
    @FXML
    private Label totalCustomersLabel;
    @FXML
    private Label activeBookingsLabel;
    @FXML
    private Label totalRevenueLabel;
    @FXML
    private Label monthlyRevenueLabel;
    @FXML
    private Label occupancyRateLabel;

    private final HotelService service = HotelService.getInstance();

    @Override
public void initialize(URL url, ResourceBundle rb) {
    refreshDashboard();

    mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
        if (newTab == dashboardTab) {
            refreshDashboard();
        } else if (newTab == bookingTab) {
            // Check if controller is null to debug FXML issues
            if (bookingController != null) {
                bookingController.loadBookings();
            }
        } else if (newTab == guestTab) {
            if (customerController != null) customerController.loadCustomers();
        } else if (newTab == roomTab) {
            if (roomController != null) roomController.loadRooms();
        } else if (newTab == billingTab) {
            if (billingController != null) billingController.loadBills();
        }
    });
}

    public void refreshDashboard() {
        int total = service.getTotalRooms();
        long available = service.getAvailableRoomsCount();
        long occupied = service.getOccupiedRoomsCount();

        totalRoomsLabel.setText(String.valueOf(total));
        availableRoomsLabel.setText(String.valueOf(available));
        occupiedRoomsLabel.setText(String.valueOf(occupied));
        totalCustomersLabel.setText(String.valueOf(service.getTotalCustomers()));
        activeBookingsLabel.setText(String.valueOf(service.getActiveBookingsCount()));
        totalRevenueLabel.setText(String.format("Rs. %.2f", service.getTotalRevenue()));
        monthlyRevenueLabel.setText(String.format("Rs. %.2f", service.getMonthlyRevenue()));

        double rate = total > 0 ? (occupied * 100.0 / total) : 0;
        occupancyRateLabel.setText(String.format("%.1f%%", rate));
    }
}
