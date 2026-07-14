package org.example.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.dao.PaymentDAO;
import org.example.model.Payment;
import org.example.model.User;
import org.example.service.PaymentService;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class PaymentHistoryController {

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, String> dateCol;
    @FXML private TableColumn<Payment, String> partyCol;
    @FXML private TableColumn<Payment, java.math.BigDecimal> amountCol;
    @FXML private TableColumn<Payment, String> directionCol;

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final PaymentService paymentService = new PaymentService();

    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPaymentDate().toString()));
        partyCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getParty().getName()));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        directionCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDirection() == Payment.Direction.IN
                        ? "Received (IN)" : "Paid Out (OUT)"));

        paymentsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        loadData();
    }

    private void loadData() {
        try {
            List<Payment> all = paymentDAO.findAll();
            paymentsTable.setItems(FXCollections.observableArrayList(all));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    @FXML
    private void handleDelete() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please click a row to select it first.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete this payment?\n\n" + selected.getParty().getName() + " - " + selected.getAmount()
                + "\nThis will reverse the balance change. This cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                paymentService.deletePayment(selected.getPaymentId());
                loadData();
            } catch (Exception e) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setContentText("Error deleting: " + e.getMessage());
                error.showAndWait();
                e.printStackTrace();
            }
        }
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