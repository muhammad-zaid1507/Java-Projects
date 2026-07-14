package org.example.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.dao.PartyDAO;
import org.example.model.Party;
import org.example.model.User;
import org.example.util.SceneSwitcher;

import java.io.IOException;
import java.util.List;

public class BalancesController {

    @FXML private TableView<Party> balancesTable;
    @FXML private TableColumn<Party, String> nameCol;
    @FXML private TableColumn<Party, String> contactCol;
    @FXML private TableColumn<Party, java.math.BigDecimal> payableCol;
    @FXML private TableColumn<Party, java.math.BigDecimal> receivableCol;

    private final PartyDAO partyDAO = new PartyDAO();
    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contact"));
        payableCol.setCellValueFactory(new PropertyValueFactory<>("payableBalance"));
        receivableCol.setCellValueFactory(new PropertyValueFactory<>("receivableBalance"));

        balancesTable.setRowFactory(tv -> {
            TableRow<Party> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openLedger(row.getItem());
                }
            });
            return row;
        });

        loadData();
    }

    private void loadData() {
        try {
            List<Party> all = partyDAO.findAll();
            balancesTable.setItems(FXCollections.observableArrayList(all));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openLedger(Party party) {
        try {
            LedgerController controller = SceneSwitcher.switchScene(stage, "/fxml/ledger.fxml");
            controller.initData(currentUser, stage, party);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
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