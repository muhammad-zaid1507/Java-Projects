package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.dao.PartyDAO;
import org.example.model.Party;
import org.example.model.User;
import org.example.util.SceneSwitcher;

import java.io.IOException;

public class NewPartyController {

    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private Label messageLabel;

    private final PartyDAO partyDAO = new PartyDAO();
    private User currentUser;
    private Stage stage;

    public void initData(User user, Stage stage) {
        this.currentUser = user;
        this.stage = stage;
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        if (name.isBlank()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Name is required.");
            return;
        }
        try {
            Party party = new Party(name, contactField.getText().trim());
            partyDAO.save(party);
            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Saved: " + name + " (id: " + party.getPartyId() + ")");
            nameField.clear();
            contactField.clear();
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error: " + e.getMessage());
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