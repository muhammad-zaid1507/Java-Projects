package org.example.ui;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.util.SceneSwitcher;

import java.io.IOException;

public class DashboardController {

    @FXML
    private javafx.scene.control.Label welcomeLabel;

    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;
        welcomeLabel.setText("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
    }

    @FXML
    private void handleNewTicket() {
        try {
            NewTicketController controller = SceneSwitcher.switchScene(stage, "/fxml/newticket.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRecordPayment() {
        try {
            PaymentController controller = SceneSwitcher.switchScene(stage, "/fxml/payment.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewBalances() {
        try {
            BalancesController controller = SceneSwitcher.switchScene(stage, "/fxml/balances.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleTicketHistory() {
        try {
            TicketHistoryController controller = SceneSwitcher.switchScene(stage, "/fxml/tickethistory.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePaymentHistory() {
        try {
            PaymentHistoryController controller = SceneSwitcher.switchScene(stage, "/fxml/paymenthistory.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddParty() {
        try {
            NewPartyController controller = SceneSwitcher.switchScene(stage, "/fxml/newparty.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            SceneSwitcher.switchScene(stage, "/fxml/login.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}