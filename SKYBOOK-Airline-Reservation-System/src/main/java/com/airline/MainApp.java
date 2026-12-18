package com.airline;

import com.airline.util.AnimationUtils;
import com.airline.util.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Entry point for the Airline Reservation System JavaFX Desktop Application.
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void init() {
        // Attempt to auto-initialize tables and seed data if database is reachable
        try {
            DBConnection.initializeDatabase();
        } catch (Exception e) {
            System.err.println("[MainApp] Notice: Database auto-initialization skipped or deferred: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("SKYBOOK - Premier Airline Reservation System");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(660);

        showLogin();
    }

    public static void showLogin() {
        switchScene("/com/airline/views/LoginView.fxml", "SKYBOOK - Sign In / Customer Registration", 1040, 680);
    }

    public static void showCustomerDashboard() {
        switchScene("/com/airline/views/CustomerDashboardView.fxml", "SKYBOOK - Customer Travel & Booking Portal", 1180, 780);
    }

    public static void showAdminDashboard() {
        switchScene("/com/airline/views/AdminDashboardView.fxml", "SKYBOOK - Fleet Operations & Revenue Control Center", 1200, 800);
    }

    private static void switchScene(String fxmlPath, String title, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);

            var cssResource = MainApp.class.getResource("/css/styles.css");
            if (cssResource != null) {
                scene.getStylesheets().add(cssResource.toExternalForm());
            }

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            AnimationUtils.fadeIn(root, 220);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("[MainApp] Failed to load FXML scene from " + fxmlPath);
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
