package org.example.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.dao.PartyDAO;
import org.example.model.Party;
import org.example.model.Payment;
import org.example.model.User;
import org.example.service.PaymentService;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class PaymentController {

    @FXML private ComboBox<Party> partyCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField amountField;
    @FXML private RadioButton inRadio;
    @FXML private RadioButton outRadio;
    @FXML private Label messageLabel;

    private final PartyDAO partyDAO = new PartyDAO();
    private final PaymentService paymentService = new PaymentService();

    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;
        loadParties();
        inRadio.setSelected(true);
    }

    private void loadParties() {
        try {
            List<Party> allParties = partyDAO.findAll();
            partyCombo.setConverter(new PartyStringConverter());
            partyCombo.setItems(FXCollections.observableArrayList(allParties));
        } catch (Exception e) {
            showError("Could not load parties: " + e.getMessage());
        }
    }

    @FXML
    private void handleSavePayment() {
        try {
            if (partyCombo.getValue() == null || datePicker.getValue() == null || amountField.getText().isBlank()) {
                showError("Please fill in party, date, and amount.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            Payment.Direction direction = inRadio.isSelected() ? Payment.Direction.IN : Payment.Direction.OUT;

            Payment payment = new Payment(partyCombo.getValue(), datePicker.getValue(), amount, direction);
            paymentService.recordPayment(payment);

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Payment saved successfully!");
            clearForm();

        } catch (NumberFormatException e) {
            showError("Amount must be a valid number.");
        } catch (Exception e) {
            showError("Error saving payment: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(msg);
    }

    private void clearForm() {
        partyCombo.setValue(null);
        datePicker.setValue(null);
        amountField.clear();
        inRadio.setSelected(true);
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