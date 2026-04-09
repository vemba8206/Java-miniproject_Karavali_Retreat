package com.karavaliretreat.controller;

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
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RoomController implements Initializable {

    @FXML
    private TableView<Room> roomTable;
    @FXML
    private TableColumn<Room, Integer> colNumber;
    @FXML
    private TableColumn<Room, String> colType;
    @FXML
    private TableColumn<Room, Double> colPrice;
    @FXML
    private TableColumn<Room, String> colStatus;
    @FXML
    private TableColumn<Room, String> colDescription;
    @FXML
    private TableColumn<Room, Void> colAction;

    @FXML
    private TextField roomNumberField;
    @FXML
    private ComboBox<String> roomTypeBox;
    @FXML
    private TextField priceField;
    @FXML
    private TextField descriptionField;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> sortBox;
    @FXML
    private Label formTitleLabel;

    private final HotelService service = HotelService.getInstance();
    private final ObservableList<Room> roomData = FXCollections.observableArrayList();
    private Room selectedRoom = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        setupComboBoxes();
        loadRooms();

        roomTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null)
                populateForm(selected);
        });

        searchField.textProperty().addListener((obs, old, val) -> onSearch());
    }

    private void setupTable() {
        colNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeString"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusString"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Price formatting
        colPrice.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("Rs. %.2f", price));
            }
        });

        // Color-coded status
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Circle dot = new Circle(5);
                    dot.setFill(status.equals("AVAILABLE") ? Color.web("#22c55e") : Color.web("#ef4444"));
                    Label lbl = new Label(status);
                    lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
                    lbl.setTextFill(status.equals("AVAILABLE") ? Color.web("#22c55e") : Color.web("#ef4444"));
                    HBox box = new HBox(6, dot, lbl);
                    box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    setGraphic(box);
                    setText(null);
                }
            }
        });

        // Action buttons
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn = new Button("Delete");
            {
                editBtn.getStyleClass().add("btn-secondary");
                delBtn.getStyleClass().add("btn-danger");
                editBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    populateForm(room);
                });
                delBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    onDeleteRoom(room);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(6, editBtn, delBtn);
                    box.setAlignment(javafx.geometry.Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        roomTable.setItems(roomData);
    }

    private void setupComboBoxes() {
        roomTypeBox.setItems(FXCollections.observableArrayList("SINGLE", "DELUXE", "SUITE"));
        roomTypeBox.setValue("SINGLE");
        sortBox.setItems(FXCollections.observableArrayList("Default", "By Price (Asc)", "By Room Number"));
        sortBox.setValue("Default");
        sortBox.setOnAction(e -> onSort());
    }

    public void loadRooms() {
        roomData.setAll(service.getAllRooms());
    }

    private void populateForm(Room room) {
        selectedRoom = room;
        formTitleLabel.setText("Edit Room #" + room.getRoomNumber());
        roomNumberField.setText(String.valueOf(room.getRoomNumber()));
        roomNumberField.setDisable(true);
        roomTypeBox.setValue(room.getType().name());
        priceField.setText(String.valueOf(room.getPricePerNight()));
        descriptionField.setText(room.getDescription());
    }

    @FXML
    private void onSaveRoom() {
        try {
            String typeStr = roomTypeBox.getValue();
            double price = Double.parseDouble(priceField.getText().trim());
            String desc = descriptionField.getText().trim();

            if (price <= 0)
                throw new Exception("Price must be positive.");

            if (selectedRoom != null) {
                // Update
                selectedRoom.setType(Room.RoomType.valueOf(typeStr));
                selectedRoom.setPricePerNight(price);
                if (!desc.isEmpty())
                    selectedRoom.setDescription(desc);
                service.updateRoom(selectedRoom);
                AlertUtil.showInfo("Success", "Room updated successfully!");
            } else {
                // Add new
                int number = service.generateRoomNumber();
                if (!roomNumberField.getText().isBlank()) {
                    number = Integer.parseInt(roomNumberField.getText().trim());
                }
                Room newRoom = new Room(number, Room.RoomType.valueOf(typeStr), price);
                if (!desc.isEmpty())
                    newRoom.setDescription(desc);
                service.addRoom(newRoom);
                AlertUtil.showInfo("Success", "Room #" + number + " added successfully!");
            }

            clearForm();
            loadRooms();
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Error", "Please enter valid numeric values.");
        } catch (Exception e) {
            AlertUtil.showError("Error", e.getMessage());
        }
    }

    private void onDeleteRoom(Room room) {
        if (AlertUtil.showConfirm("Delete Room", "Delete Room #" + room.getRoomNumber() + "? This cannot be undone.")) {
            if (service.deleteRoom(room.getRoomNumber())) {
                AlertUtil.showInfo("Deleted", "Room deleted successfully.");
                loadRooms();
            } else {
                AlertUtil.showError("Cannot Delete", "Room has an active booking and cannot be deleted.");
            }
        }
    }

    @FXML
    private void onNewRoom() {
        clearForm();
    }

    @FXML
    private void onSearch() {
        String q = searchField.getText().trim();
        List<Room> results = q.isEmpty() ? service.getAllRooms() : service.searchRooms(q);
        roomData.setAll(results);
    }

    @FXML
    private void onSort() {
        String s = sortBox.getValue();
        List<Room> sorted = switch (s) {
            case "By Price (Asc)" -> service.sortRoomsByPrice();
            case "By Room Number" -> service.sortRoomsByNumber();
            default -> service.getAllRooms();
        };
        roomData.setAll(sorted);
    }

    private void clearForm() {
        selectedRoom = null;
        formTitleLabel.setText("Add New Room");
        roomNumberField.clear();
        roomNumberField.setDisable(false);
        roomTypeBox.setValue("SINGLE");
        priceField.clear();
        descriptionField.clear();
        roomTable.getSelectionModel().clearSelection();
    }
}
