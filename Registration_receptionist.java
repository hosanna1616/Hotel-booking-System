package com.example.roommanagment_final;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;


public class Registration_receptionist {
    private final Scene scene;


    public Registration_receptionist(Stage stage) {
        AnchorPane root = new AnchorPane();
        root.setPrefSize(536, 331);
        root.setStyle("-fx-background-color: #f5e1c0;");

        // Labels
        Label nameLabel = new Label("Name");
        Label userIdLabel = new Label("User id");
        Label passwordLabel = new Label("Password");
        Label confirmPasswordLabel = new Label("Confirm Password");

        nameLabel.setLayoutX(83);
        nameLabel.setLayoutY(43);
        userIdLabel.setLayoutX(83);
        userIdLabel.setLayoutY(88);
        passwordLabel.setLayoutX(77);
        passwordLabel.setLayoutY(130);
        confirmPasswordLabel.setLayoutX(74);
        confirmPasswordLabel.setLayoutY(177);

        // Text Fields
        TextField nameField = new TextField();
        TextField userIdField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField confirmPasswordField = new PasswordField();

        nameField.setLayoutX(144);
        nameField.setLayoutY(39);
        userIdField.setLayoutX(144);
        userIdField.setLayoutY(84);
        passwordField.setLayoutX(144);
        passwordField.setLayoutY(126);
        confirmPasswordField.setLayoutX(177);
        confirmPasswordField.setLayoutY(173);

        // Buttons
        Button registerButton = new Button("Register");
        Button homeButton = new Button("Home");
        Button backButton = new Button("Back");

        registerButton.setLayoutX(353);
        registerButton.setLayoutY(260);
        registerButton.setFont(Font.font("System Bold", 15));

        homeButton.setLayoutX(14);
        homeButton.setLayoutY(14);
        homeButton.setOnAction(e -> goToHomePage(stage));

        backButton.setLayoutX(70);
        backButton.setLayoutY(14);
        backButton.setOnAction(e -> goBack(stage));

        // Add everything to the root pane
        root.getChildren().addAll(nameLabel, userIdLabel, passwordLabel, confirmPasswordLabel,
                nameField, userIdField, passwordField, confirmPasswordField,
                registerButton, homeButton, backButton);
        registerButton.setOnAction(e -> {
            try {
                String name = nameField.getText();
                String userId = userIdField.getText();
                String password = passwordField.getText();
                String confirmPassword = confirmPasswordField.getText();

                if (name.isEmpty() || userId.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    throw new IllegalArgumentException("All fields must be filled.");
                } else if (!password.equals(confirmPassword)) {
                    throw new IllegalArgumentException("make sure you upload same password twice!");

                }

                // Simulate successful registration
                registerUser(userId, name, password, "Receptionist");// sending it to the database


            } catch (IllegalArgumentException ex) {
                showAlert("Error", ex.getMessage());
            } catch (Exception ex) {
                showAlert("Error", "An unexpected error occurred: " + ex.getMessage());
            }
        });

        scene = new Scene(root, 536, 331);
        stage.setScene(scene);
        stage.setTitle("Register Receptionist");
    }

    public Scene getScene() {
        return scene;
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    private void goToHomePage(Stage stage) {
        HomePage homePage = new HomePage(stage);  // Make sure you pass stage properly in HomePage constructor
        stage.setScene(homePage.getScene());
    }

    private void goBack(Stage stage) {
        DashboardAdmin admindashboard = new DashboardAdmin(stage);  // Make sure you pass stage properly in HomePage constructor
        stage.setScene(admindashboard.getScene());
    }


    public void registerUser(String userId, String name, String password, String role) {
        String checkQuery = "SELECT COUNT(*) FROM users WHERE user_id = ?";
        String insertQuery = "INSERT INTO users (user_id, name, password, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
             PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {

            // Check if user ID already exists
            checkStmt.setString(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);

            if (count > 0) {
                showAlert("Error", "User ID is already taken. Please use another User ID.");
                return;
            }

            // If not taken, proceed with registration
            insertStmt.setString(1, userId);
            insertStmt.setString(2, name);
            insertStmt.setString(3, password);
            insertStmt.setString(4, role);

            int rowsAffected = insertStmt.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Success", "User registered successfully!");
            }
        } catch (SQLException e) {
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
