package com.example.roommanagment_final;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.Connection;


public class Login {
    private final Scene scene;
    public Login(Stage stage) {
        // Create root container
        AnchorPane root = new AnchorPane();
        root.setStyle("-fx-background-color: #f5e1c0;");

        // Labels
        Label roleLabel = new Label("Select role:");
        roleLabel.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, javafx.scene.text.FontPosture.ITALIC, 14));
        roleLabel.setLayoutX(105);
        roleLabel.setLayoutY(63);

        Label nameLabel = new Label("Name:");
        nameLabel.setFont(Font.font(14));
        nameLabel.setLayoutX(105);
        nameLabel.setLayoutY(102);

        Label userIdLabel = new Label("UserId:");
        userIdLabel.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, javafx.scene.text.FontPosture.ITALIC, 14));
        userIdLabel.setLayoutX(105);
        userIdLabel.setLayoutY(152);

        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, javafx.scene.text.FontPosture.ITALIC, 14));
        passwordLabel.setLayoutX(105);
        passwordLabel.setLayoutY(202);

        // Text fields
        TextField nameField = new TextField();
        nameField.setLayoutX(162);
        nameField.setLayoutY(100);

        TextField userIdField = new TextField();
        userIdField.setLayoutX(162);
        userIdField.setLayoutY(150);

        PasswordField passwordField = new PasswordField();
        passwordField.setLayoutX(175);
        passwordField.setLayoutY(198);

        // ComboBox
        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.setLayoutX(182);
        roleComboBox.setLayoutY(61);
        roleComboBox.setPrefWidth(150);
        roleComboBox.getItems().addAll("Admin", "Receptionist");

        // Buttons
        Button loginButton = new Button("Login");
        loginButton.setLayoutX(293);
        loginButton.setLayoutY(288);
        loginButton.setPrefSize(78, 39);

        Button cancelButton = new Button("Cancel");
        cancelButton.setLayoutX(413);
        cancelButton.setLayoutY(288);
        cancelButton.setPrefSize(78, 39);

        Button homeButton = new Button("Home");
        homeButton.setLayoutX(14);
        homeButton.setLayoutY(14);
        homeButton.setOnAction(e -> goToHomePage(stage));

        // Add components to root pane
        root.getChildren().addAll(roleLabel, nameLabel, userIdLabel, passwordLabel,
                nameField, userIdField, passwordField, roleComboBox,
                loginButton, cancelButton, homeButton);


        // Login button action
        loginButton.setOnAction(e -> {
            String role = roleComboBox.getValue();
            String name = nameField.getText();
            String userIdText = userIdField.getText();
            String password = passwordField.getText();

            if (role == null || name.isEmpty() || userIdText.isEmpty() || password.isEmpty()) {
                showAlert("Error", "All fields must be filled.");
                return;
            }

            try {
                int userId = Integer.parseInt(userIdText); // Parse userId to integer for DB comparison
                Connection connection = DatabaseConnection.getConnection();
                String query = "SELECT * FROM users WHERE user_id = ? AND name = ? AND password = ? AND role = ?";
                var statement = connection.prepareStatement(query);
                statement.setInt(1, userId);
                statement.setString(2, name);
                statement.setString(3, password);
                statement.setString(4, role.toLowerCase()); // Match DB enum format

                var resultSet = statement.executeQuery();

                if (resultSet.next()) {
                    if (role.equals("Admin")) {
                        DashboardAdmin adminPage = new DashboardAdmin(stage);
                        stage.setScene(adminPage.getScene());
                    } else {
                        DashboardReceptionist receptionistPage = new DashboardReceptionist(stage);
                        stage.setScene(receptionistPage.getScene());
                    }
                } else {
                    showAlert("Login Failed", "Please provide information correctly!");
                }

                connection.close();
            } catch (NumberFormatException ex) {
                showAlert("Error", "UserId must be a number.");
            } catch (Exception ex) {
                showAlert("Error", "An unexpected error occurred: " + ex.getMessage());
            }
        });


        // Cancel button action
        cancelButton.setOnAction(e -> {
            nameField.clear();
            userIdField.clear();
            passwordField.clear();
            roleComboBox.setValue(null);
        });

        scene = new Scene(root, 640, 420);
        stage.setTitle("Login");
    }

    public Scene getScene() {
        return scene;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    private void goToHomePage(Stage stage) {
        HomePage homePage = new HomePage(stage);
        stage.setScene(homePage.getScene());
    }

}
