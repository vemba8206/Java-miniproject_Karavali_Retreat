package com.karavaliretreat.controller;

import com.karavaliretreat.model.Booking;
import com.karavaliretreat.model.Customer;
import com.karavaliretreat.model.Room;
import com.karavaliretreat.service.HotelService;
import com.karavaliretreat.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class BookingController implements Initializable {

    @FXML
    private TableView<Booking> bookingTable;
    @FXML
    private TableColumn<Booking, String> colBookingId;
    @FXML
    private TableColumn<Booking, String> colCustomerId;
    @FXML
    private TableColumn<Booking, Integer> colRoomNumber;
    @FXML
    private TableColumn<Booking, LocalDate> colCheckIn;
    @FXML
    private TableColumn<Booking, LocalDate> colCheckOut;
    @FXML
    private TableColumn<Booking, Double> colAmount;
    @FXML
    private TableColumn<Booking, String> colBookingStatus;
    @FXML
    private TableColumn<Booking, Void> colBookingAction;

    @FXML
    private ComboBox<String> customerCombo;
    @FXML
    private ComboBox<Integer> roomCombo;
    @FXML
    private DatePicker checkInPicker;
    @FXML
    private DatePicker checkOutPicker;
    @FXML
    private TextArea notesArea;
    @FXML
    private Label previewLabel;
    @FXML
    private ComboBox<String> filterCombo;

    private final HotelService service = HotelService.getInstance();
    private final ObservableList<Booking> bookingData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        setupForm();
        loadBookings();

        checkInPicker.valueProperty().addListener((obs, o, v) -> updatePreview());
        checkOutPicker.valueProperty().addListener((obs, o, v) -> updatePreview());
        roomCombo.valueProperty().addListener((obs, o, v) -> updatePreview());
        filterCombo.valueProperty().addListener((obs, o, v) -> applyFilter());
    }

    private void setupTable() {
        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colBookingStatus.setCellValueFactory(new PropertyValueFactory<>("statusString"));

        colAmount.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("Rs. %.2f", amount));
            }
        });

        colBookingStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(status);
                setStyle(switch (status) {
                    case "ACTIVE" -> "-fx-text-fill: #22c55e; -fx-font-weight: bold;";
                    case "CHECKED_OUT" -> "-fx-text-fill: #94a3b8; -fx-font-weight: bold;";
                    case "CANCELLED" -> "-fx-text-fill: #ef4444; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });

        colBookingAction.setCellFactory(col -> new TableCell<>() {
            private final Button checkoutBtn = new Button("Checkout");
            private final Button cancelBtn = new Button("Cancel");
            {
                checkoutBtn.getStyleClass().add("btn-primary");
                cancelBtn.getStyleClass().add("btn-danger");
                checkoutBtn.setOnAction(e -> onCheckout(getTableView().getItems().get(getIndex())));
                cancelBtn.setOnAction(e -> onCancelBooking(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Booking b = getTableView().getItems().get(getIndex());
                if (b != null && b.getStatus() == Booking.BookingStatus.ACTIVE) {
                    HBox box = new HBox(6, checkoutBtn, cancelBtn);
                    box.setAlignment(javafx.geometry.Pos.CENTER);
                    setGraphic(box);
                } else {
                    setGraphic(null);
                }
            }
        });

        bookingTable.setItems(bookingData);
    }

    private void setupForm() {
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));
        filterCombo.setItems(FXCollections.observableArrayList("All", "Active", "Checked Out", "Cancelled"));
        filterCombo.setValue("All");
    }

    private void updatePreview() {
        try {
            Integer roomNum = roomCombo.getValue();
            LocalDate in = checkInPicker.getValue();
            LocalDate out = checkOutPicker.getValue();

            if (roomNum != null && in != null && out != null && out.isAfter(in)) {
                service.getRoomByNumber(roomNum).ifPresent(room -> {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(in, out);
                    double total = days * room.getPricePerNight() * 1.12;
                    previewLabel.setText(String.format("Room #%d (%s) | %d nights | Total: $%.2f",
                            roomNum, room.getType().name(), days, total));
                });
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    private void onCreateBooking() {
        try {
            String custSel = customerCombo.getValue();
            Integer roomNum = roomCombo.getValue();
            LocalDate checkIn = checkInPicker.getValue();
            LocalDate checkOut = checkOutPicker.getValue();

            if (custSel == null || roomNum == null || checkIn == null || checkOut == null) {
                AlertUtil.showError("Validation", "Please fill all required fields.");
                return;
            }

            String customerId = custSel.split(" - ")[0];
            Booking booking = service.createBooking(customerId, roomNum, checkIn, checkOut, notesArea.getText());
            AlertUtil.showInfo("Confirmed", "Booking " + booking.getBookingId() + " created!");
            clearForm();
            loadBookings();
        } catch (Exception e) {
            AlertUtil.showError("Booking Error", e.getMessage());
        }
    }

    private void onCheckout(Booking booking) {
        if (AlertUtil.showConfirm("Checkout", "Proceed with checkout?")) {
            try {
                service.checkOut(booking.getBookingId());
                loadBookings();
            } catch (Exception e) {
                AlertUtil.showError("Checkout Error", e.getMessage());
            }
        }
    }

    private void onCancelBooking(Booking booking) {
        if (AlertUtil.showConfirm("Cancel", "Cancel this booking?")) {
            if (service.cancelBooking(booking.getBookingId())) {
                loadBookings();
            }
        }
    }

    public void loadBookings() {
        // 1. Refresh the main TableView
        bookingData.setAll(service.getAllBookings());

        // 2. REFRESH GUEST DROPDOWN (Crucial for seeing new guests)
        List<com.karavaliretreat.model.Customer> customers = service.getAllCustomers();
        javafx.collections.ObservableList<String> custIds = javafx.collections.FXCollections.observableArrayList();
        customers.forEach(c -> custIds.add(c.getCustomerId() + " - " + c.getName()));
        customerCombo.setItems(custIds);

        // 3. REFRESH ROOM DROPDOWN (Crucial for seeing updated room availability)
        List<com.karavaliretreat.model.Room> available = service.getAvailableRooms();
        javafx.collections.ObservableList<Integer> roomNums = javafx.collections.FXCollections.observableArrayList();
        available.forEach(r -> roomNums.add(r.getRoomNumber()));
        roomCombo.setItems(roomNums);
    }

    private void applyFilter() {
        String filter = filterCombo.getValue();
        List<Booking> all = service.getAllBookings();
        List<Booking> filtered = switch (filter) {
            case "Active" -> all.stream().filter(b -> b.getStatus() == Booking.BookingStatus.ACTIVE).toList();
            case "Checked Out" -> all.stream().filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT).toList();
            case "Cancelled" -> all.stream().filter(b -> b.getStatus() == Booking.BookingStatus.CANCELLED).toList();
            default -> all;
        };
        bookingData.setAll(filtered);
    }

    private void clearForm() {
        customerCombo.setValue(null);
        roomCombo.setValue(null);
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));
        notesArea.clear();
        previewLabel.setText("Select room and dates to preview charges");
    }
}
