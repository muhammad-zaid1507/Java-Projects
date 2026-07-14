package org.example.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.dao.TicketDAO;
import org.example.model.Ticket;
import org.example.model.User;
import org.example.service.TicketService;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class TicketHistoryController {

    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, String> dateCol;
    @FXML private TableColumn<Ticket, String> passengerCol;
    @FXML private TableColumn<Ticket, String> sectorCol;
    @FXML private TableColumn<Ticket, String> vendorCol;
    @FXML private TableColumn<Ticket, String> customerCol;
    @FXML private TableColumn<Ticket, java.math.BigDecimal> purchaseCol;
    @FXML private TableColumn<Ticket, java.math.BigDecimal> saleCol;
    @FXML private TableColumn<Ticket, java.math.BigDecimal> profitCol;

    private final TicketDAO ticketDAO = new TicketDAO();
    private final TicketService ticketService = new TicketService();

    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTicketDate().toString()));
        passengerCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getServiceType() + ": " + data.getValue().getPassengerName()));
        sectorCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getSector()));
        vendorCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getVendor().getName()));
        customerCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCustomer().getName()));
        purchaseCol.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));
        saleCol.setCellValueFactory(new PropertyValueFactory<>("salePrice"));
        profitCol.setCellValueFactory(new PropertyValueFactory<>("profit"));

        ticketsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        loadData();
    }

    private void loadData() {
        try {
            List<Ticket> all = ticketDAO.findAll();
            ticketsTable.setItems(FXCollections.observableArrayList(all));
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
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No selection");
            alert.setContentText("Please click a row to select it first.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete this entry?\n\n" + selected.getServiceType() + ": " + selected.getPassengerName()
                + "\nThis will also reverse the balance changes it made. This cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                ticketService.deleteTicket(selected.getTicketId());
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