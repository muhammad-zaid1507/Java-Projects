package org.example.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.dao.LedgerDAO;
import org.example.model.LedgerEntry;
import org.example.model.Party;
import org.example.model.User;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.util.List;

public class LedgerController {

    @FXML private Label titleLabel;
    @FXML private Label balanceLabel;
    @FXML private TableView<LedgerEntry> ledgerTable;
    @FXML private TableColumn<LedgerEntry, String> dateCol;
    @FXML private TableColumn<LedgerEntry, String> descCol;
    @FXML private TableColumn<LedgerEntry, String> debitCol;
    @FXML private TableColumn<LedgerEntry, String> creditCol;
    @FXML private TableColumn<LedgerEntry, String> balanceCol;

    private final LedgerDAO ledgerDAO = new LedgerDAO();
    private User currentUser;
    private Stage stage;
    private Party party;

    public void initData(User user, Stage stage, Party party) {
        this.currentUser = user;
        this.stage = stage;
        this.party = party;

        titleLabel.setText("Ledger: " + party.getName());

        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate().toString()));
        descCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        debitCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDebit().compareTo(java.math.BigDecimal.ZERO) == 0 ? "" : d.getValue().getDebit().toString()));
        creditCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCredit().compareTo(java.math.BigDecimal.ZERO) == 0 ? "" : d.getValue().getCredit().toString()));
        balanceCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBalance().toString()));

        loadData();
    }

    private void loadData() {
        try {
            List<LedgerEntry> entries = ledgerDAO.getLedgerEntries(party.getPartyId());
            ledgerTable.setItems(FXCollections.observableArrayList(entries));
            if (!entries.isEmpty()) {
                LedgerEntry last = entries.get(entries.size() - 1);
                balanceLabel.setText("Current Balance: " + last.getBalance());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExportPdf() {
        try {
            String desktopPath = "D:/KhalidTravels/";
            new java.io.File(desktopPath).mkdirs();
            String fileName = "Ledger_" + party.getName().replaceAll("\\s+", "_") + "_" + java.time.LocalDate.now() + ".pdf";
            String fullPath = desktopPath + fileName;

            List<LedgerEntry> entries = ledgerDAO.getLedgerEntries(party.getPartyId());
            org.example.util.PdfExporter.exportLedger(party, entries, fullPath);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("PDF Exported");
            alert.setHeaderText(null);
            alert.setContentText("Saved to:\n" + fullPath);
            alert.showAndWait();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Failed");
            alert.setHeaderText(null);
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            BalancesController controller = SceneSwitcher.switchScene(stage, "/fxml/balances.fxml");
            controller.initData(currentUser, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}