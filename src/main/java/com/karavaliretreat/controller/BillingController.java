package com.karavaliretreat.controller;

import com.karavaliretreat.model.Bill;
import com.karavaliretreat.service.DataStore;
import com.karavaliretreat.service.HotelService;
import com.karavaliretreat.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class BillingController implements Initializable {

    @FXML private TableView<Bill> billTable;
    @FXML private TableColumn<Bill, String> colBillId;
    @FXML private TableColumn<Bill, String> colBillCustomer;
    @FXML private TableColumn<Bill, Integer> colBillRoom;
    @FXML private TableColumn<Bill, Long> colBillNights;
    @FXML private TableColumn<Bill, Double> colBillTotal;
    @FXML private TableColumn<Bill, LocalDateTime> colBillDate;
    @FXML private TableColumn<Bill, Void> colBillAction;

    @FXML private VBox invoicePanel;
    @FXML private Label inv_billId, inv_bookingId, inv_customer, inv_room, inv_type;
    @FXML private Label inv_rate, inv_nights, inv_roomCharges, inv_tax, inv_total, inv_date;
    @FXML private Label totalRevenueLabel, totalBillsLabel;

    private final HotelService service = HotelService.getInstance();
    private final ObservableList<Bill> billData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        loadBills();

        billTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) showInvoice(sel);
        });
    }

    private void setupTable() {
        colBillId.setCellValueFactory(new PropertyValueFactory<>("billId"));
        colBillCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colBillRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colBillNights.setCellValueFactory(new PropertyValueFactory<>("numberOfDays"));
        colBillTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colBillDate.setCellValueFactory(new PropertyValueFactory<>("generatedAt"));

        // Column Formatting: Numeric only (No symbols)
        colBillTotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("%.2f", amount));
                if (!empty && amount != null)
                    setStyle("-fx-text-fill: #22c55e; -fx-font-weight: bold;");
            }
        });

        colBillDate.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime dt, boolean empty) {
                super.updateItem(dt, empty);
                setText(empty || dt == null ? null : dt.toLocalDate().toString());
            }
        });

        // Action Column: Button text updated to "Save"
        colBillAction.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn = new Button("View");
            private final Button saveBtn = new Button("Save"); // Corrected text here

            {
                viewBtn.getStyleClass().add("btn-secondary");
                saveBtn.getStyleClass().add("btn-primary");
                viewBtn.setOnAction(e -> showInvoice(getTableView().getItems().get(getIndex())));
                saveBtn.setOnAction(e -> saveBillToFile(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(6, viewBtn, saveBtn);
                    box.setAlignment(javafx.geometry.Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        billTable.setItems(billData);
    }

    public void loadBills() {
        billData.setAll(service.getAllBills());
        totalBillsLabel.setText(String.valueOf(billData.size()));
        double revenue = billData.stream().mapToDouble(Bill::getTotalAmount).sum();
        totalRevenueLabel.setText(String.format("%.2f", revenue));
    }

    private void showInvoice(Bill bill) {
        inv_billId.setText(bill.getBillId());
        inv_bookingId.setText(bill.getBookingId());
        inv_customer.setText(bill.getCustomerName() + " (" + bill.getCustomerId() + ")");
        inv_room.setText("Room #" + bill.getRoomNumber());
        inv_type.setText(bill.getRoomType());
        
        inv_rate.setText(String.format("%.2f / night", bill.getPricePerNight()));
        inv_nights.setText(String.valueOf(bill.getNumberOfDays()));
        inv_roomCharges.setText(String.format("%.2f", bill.getRoomCharges()));
        inv_tax.setText(String.format("%.2f (12%%)", bill.getTaxAmount()));
        inv_total.setText(String.format("%.2f", bill.getTotalAmount()));
        
        inv_date.setText(bill.getGeneratedAt().toLocalDate().toString());
        invoicePanel.setVisible(true);
    }

    private void saveBillToFile(Bill bill) {
        DataStore.saveBillToTextFile(bill);
        AlertUtil.showInfo("Saved", "Invoice saved to:\n" + DataStore.getDataDirectory() +
                "/Invoice_" + bill.getBillId() + ".txt");
    }

    @FXML
    private void onRefresh() {
        loadBills();
    }
}