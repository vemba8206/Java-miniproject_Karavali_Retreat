package com.karavaliretreat.controller;

import com.karavaliretreat.model.Customer;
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
import java.util.List;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    @FXML
    private TableView<Customer> customerTable;
    @FXML
    private TableColumn<Customer, String> colId;
    @FXML
    private TableColumn<Customer, String> colName;
    @FXML
    private TableColumn<Customer, String> colEmail;
    @FXML
    private TableColumn<Customer, String> colPhone;
    @FXML
    private TableColumn<Customer, String> colAddress;
    @FXML
    private TableColumn<Customer, String> colIdProof;
    @FXML
    private TableColumn<Customer, Void> colAction;

    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField addressField;
    @FXML
    private TextField idProofField;
    @FXML
    private TextField searchField;
    @FXML
    private Label formTitleLabel;
    @FXML
    private Label customerIdLabel;

    private final HotelService service = HotelService.getInstance();
    private final ObservableList<Customer> customerData = FXCollections.observableArrayList();
    private Customer selectedCustomer = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        loadCustomers();

        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null)
                populateForm(sel);
        });

        searchField.textProperty().addListener((obs, old, val) -> onSearch());
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colIdProof.setCellValueFactory(new PropertyValueFactory<>("idProof"));

        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn = new Button("Delete");
            {
                editBtn.getStyleClass().add("btn-secondary");
                delBtn.getStyleClass().add("btn-danger");
                editBtn.setOnAction(e -> populateForm(getTableView().getItems().get(getIndex())));
                delBtn.setOnAction(e -> onDeleteCustomer(getTableView().getItems().get(getIndex())));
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

        customerTable.setItems(customerData);
    }

    public void loadCustomers() {
        customerData.setAll(service.getAllCustomers());
    }

    private void populateForm(Customer c) {
        selectedCustomer = c;
        formTitleLabel.setText("Edit Customer");
        customerIdLabel.setText("ID: " + c.getCustomerId());
        nameField.setText(c.getName());
        emailField.setText(c.getEmail());
        phoneField.setText(c.getPhone());
        addressField.setText(c.getAddress());
        idProofField.setText(c.getIdProof());
    }

    @FXML
    private void onSaveCustomer() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String idProof = idProofField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            AlertUtil.showError("Validation Error", "Name, email, and phone are required.");
            return;
        }

        if (selectedCustomer != null) {
            selectedCustomer.setName(name);
            selectedCustomer.setEmail(email);
            selectedCustomer.setPhone(phone);
            selectedCustomer.setAddress(address);
            selectedCustomer.setIdProof(idProof);
            service.updateCustomer(selectedCustomer);
            AlertUtil.showInfo("Updated", "Customer record updated successfully.");
        } else {
            Customer c = service.addCustomer(name, email, phone, address, idProof);
            AlertUtil.showInfo("Added", "Customer added with ID: " + c.getCustomerId());
        }

        clearForm();
        loadCustomers();
    }

    private void onDeleteCustomer(Customer c) {
        if (AlertUtil.showConfirm("Delete Customer", "Delete customer '" + c.getName() + "'?")) {
            if (service.deleteCustomer(c.getCustomerId())) {
                AlertUtil.showInfo("Deleted", "Customer removed successfully.");
                loadCustomers();
            } else {
                AlertUtil.showError("Cannot Delete", "Customer has an active booking.");
            }
        }
    }

    @FXML
    private void onNewCustomer() {
        clearForm();
    }

    @FXML
    private void onSearch() {
        String q = searchField.getText().trim();
        List<Customer> results = q.isEmpty() ? service.getAllCustomers() : service.searchCustomers(q);
        customerData.setAll(results);
    }

    private void clearForm() {
        selectedCustomer = null;
        formTitleLabel.setText("Add New Customer");
        customerIdLabel.setText("ID: Auto-generated");
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        addressField.clear();
        idProofField.clear();
        customerTable.getSelectionModel().clearSelection();
    }
}
