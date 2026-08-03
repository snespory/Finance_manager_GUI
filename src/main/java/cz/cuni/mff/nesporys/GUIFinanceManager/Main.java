package cz.cuni.mff.nesporys.GUIFinanceManager;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main entry point for the Finance Manager JavaFX application.
 * Handles application startup, scene management, and provides access to the main Stage.
 */
public class Main extends Application {
    /** Reference to the main application Stage */
    private static Stage s;

    /**
     * Initializes and displays the primary stage with the login scene.
     *
     * @param stage the primary stage for this application
     * @throws IOException if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FMWrapper.init();
        Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));

        s = stage;
        s.setTitle("Finance Manager");
        s.setScene(new Scene(root));
        s.show();
    }

    /**
     * Main method to launch the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * Changes the current scene of the main stage to the specified FXML file.
     * Runs on the JavaFX Application Thread.
     *
     * @param scene the path to the FXML file for the new scene
     */
    public static void setScene(String scene) {
        Platform.runLater(() -> {
            try {
                Parent p = FXMLLoader.load(Main.class.getResource(scene));
                s.setScene(new Scene(p));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

}