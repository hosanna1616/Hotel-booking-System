package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Contact {
    private final Scene scene;

    public Contact(Stage stage) {
        AnchorPane root = new AnchorPane();
        root.setPrefSize(400, 300); // Small page size
        root.setStyle("-fx-background-color: #f5e1c0;");

        // Home Button (Top-Left Corner)
        Button homeButton = new Button("Home");
        homeButton.setLayoutX(10);
        homeButton.setLayoutY(10);
        homeButton.setOnAction(e -> goToHomePage(stage)); // Define action manually

        // Labels for Contact Info
        Label title = new Label("Contact Us");
        title.setLayoutX(120);
        title.setLayoutY(20);
        title.setFont(Font.font("System Bold", 20));

        Label phoneLabel = new Label("Phone: Loading...");
        phoneLabel.setLayoutX(50);
        phoneLabel.setLayoutY(80);
        phoneLabel.setFont(Font.font("Times New Roman Bold", 15));

        Label emailLabel = new Label("Email: Loading...");
        emailLabel.setLayoutX(50);
        emailLabel.setLayoutY(110);
        emailLabel.setFont(Font.font("Times New Roman Bold", 15));

        Label addressLabel = new Label("Address: Loading...");
        addressLabel.setLayoutX(50);
        addressLabel.setLayoutY(140);
        addressLabel.setFont(Font.font("Times New Roman Bold", 15));

        Label socialLabel = new Label("Social: Loading...");
        socialLabel.setLayoutX(50);
        socialLabel.setLayoutY(170);
        socialLabel.setFont(Font.font("Times New Roman Bold", 15));

        // Load contact details from database
        loadContactInfo(phoneLabel, emailLabel, addressLabel, socialLabel);

        // Add components to root layout
        root.getChildren().addAll(homeButton, title, phoneLabel, emailLabel, addressLabel, socialLabel);

        scene = new Scene(root);
    }

    public Scene getScene() {
        return scene;
    }

    // Method to retrieve contact details from database
    private void loadContactInfo(Label phoneLabel, Label emailLabel, Label addressLabel, Label socialLabel) {
        String query = "SELECT phone_number, email, physical_address, social_media_links FROM contactt WHERE id = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                phoneLabel.setText("Phone: " + rs.getString("phone_number"));
                emailLabel.setText("Email: " + rs.getString("email"));
                addressLabel.setText("Address: " + rs.getString("physical_address"));
                socialLabel.setText("Social: " + rs.getString("social_media_links"));
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void goToHomePage(Stage stage) {
        HomePage homePage = new HomePage(stage);  // Make sure you pass stage properly in HomePage constructor
        stage.setScene(homePage.getScene());
    }

}


