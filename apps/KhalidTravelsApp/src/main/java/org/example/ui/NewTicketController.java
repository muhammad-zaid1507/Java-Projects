package org.example.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.dao.PartyDAO;
import org.example.model.Party;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.service.TicketService;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class NewTicketController {

    @FXML private ComboBox<Ticket.ServiceType> serviceTypeCombo;
    @FXML private TextField passengerField;
    @FXML private TextField sectorField;
    @FXML private TextField exoField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<Party> vendorCombo;
    @FXML private ComboBox<Party> customerCombo;
    @FXML private TextField purchaseField;
    @FXML private TextField saleField;
    @FXML private Label messageLabel;

    private final PartyDAO partyDAO = new PartyDAO();
    private final TicketService ticketService = new TicketService();

    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;

        serviceTypeCombo.setItems(FXCollections.observableArrayList(Ticket.ServiceType.values()));
        serviceTypeCombo.setValue(Ticket.ServiceType.TICKET);

        loadParties();
    }

    private void loadParties() {
        try {
            List<Party> allParties = partyDAO.findAll();
            PartyStringConverter converter = new PartyStringConverter();
            vendorCombo.setConverter(converter);
            customerCombo.setConverter(converter);
            vendorCombo.setItems(FXCollections.observableArrayList(allParties));
            customerCombo.setItems(FXCollections.observableArrayList(allParties));
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Could not load parties: " + e.getMessage());
        }
    }

    @FXML
    private void handleSaveTicket() {
        try {
            if (passengerField.getText().isBlank() || vendorCombo.getValue() == null
                    || customerCombo.getValue() == null || datePicker.getValue() == null
                    || serviceTypeCombo.getValue() == null) {
                showError("Please fill in service type, passenger, date, vendor and customer.");
                return;
            }

            BigDecimal purchase = new BigDecimal(purchaseField.getText().trim());
            BigDecimal sale = new BigDecimal(saleField.getText().trim());

            Ticket ticket = new Ticket(
                    serviceTypeCombo.getValue(),
                    passengerField.getText().trim(),
                    sectorField.getText().trim(),
                    exoField.getText().trim(),
                    datePicker.getValue(),
                    vendorCombo.getValue(),
                    customerCombo.getValue(),
                    purchase,
                    sale
            );

            ticketService.createTicket(ticket);

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Saved! Profit: " + ticket.getProfit());
            clearForm();

        } catch (NumberFormatException e) {
            showError("Purchase and Sale price must be valid numbers.");
        } catch (Exception e) {
            showError("Error saving: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(msg);
    }

    private void clearForm() {
        passengerField.clear();
        sectorField.clear();
        exoField.clear();
        datePicker.setValue(null);
        vendorCombo.setValue(null);
        customerCombo.setValue(null);
        purchaseField.clear();
        saleField.clear();
        serviceTypeCombo.setValue(Ticket.ServiceType.TICKET);
    }

    @FXML
    private void handleBack() {
        try {
            DashboardController controller = SceneSwitcher.switchScene(stage, "/fxml/dashboard.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}