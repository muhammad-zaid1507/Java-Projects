package org.example.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class SceneSwitcher {

    /**
     * Switches the given Stage to a new FXML screen, while preserving
     * whether the window was maximized and its current size.
     */
    public static <T> T switchScene(Stage stage, String fxmlPath) throws IOException {
        boolean wasMaximized = stage.isMaximized();
        double width = stage.getWidth();
        double height = stage.getHeight();

        URL url = SceneSwitcher.class.getResource(fxmlPath);
        FXMLLoader loader = new FXMLLoader(url);
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setScene(scene);

        if (wasMaximized) {
            stage.setMaximized(true);
        } else {
            stage.setWidth(width);
            stage.setHeight(height);
        }

        return loader.getController();
    }
}