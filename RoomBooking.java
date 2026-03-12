package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RoomBooking {
    private final Scene scene;

    private final int roomNumber;
    private final double roomPrice;

    public RoomBooking(Stage stage, int roomNumber, double roomPrice) {
        this.roomNumber = roomNumber;
        this.roomPrice = roomPrice;

        AnchorPane root = new AnchorPane();
        root.setPrefSize(643, 422);
        root.setStyle("-fx-background-color: #f5e1c0;");

        // Labels
        Label nameLabel = new Label("Name:");
        nameLabel.setLayoutX(95);
        nameLabel.setLayoutY(70);

        Label phoneLabel = new Label("Phone_no:");
        phoneLabel.setLayoutX(95);
        phoneLabel.setLayoutY(116);

        Label paymentLabel = new Label("Payment Method:");
        paymentLabel.setLayoutX(95);
        paymentLabel.setLayoutY(157);

        Label checkinLabel = new Label("Check-in Date:");
        checkinLabel.setLayoutX(95);
        checkinLabel.setLayoutY(211);

        Label checkoutLabel = new Label("Check-out Date:");
        checkoutLabel.setLayoutX(95);
        checkoutLabel.setLayoutY(257);

        // Input fields
        TextField nameField = new TextField();
        nameField.setLayoutX(162);
        nameField.setLayoutY(68);

        TextField phoneField = new TextField();
        phoneField.setLayoutX(173);
        phoneField.setLayoutY(114);

        ChoiceBox<String> paymentChoice = new ChoiceBox<>();
        paymentChoice.setLayoutX(255);
        paymentChoice.setLayoutY(155);
        paymentChoice.getItems().addAll("Credit Card", "Debit Card", "Cash");

        DatePicker checkinDate = new DatePicker();
        checkinDate.setLayoutX(211);
        checkinDate.setLayoutY(209);

        DatePicker checkoutDate = new DatePicker();
        checkoutDate.setLayoutX(211);
        checkoutDate.setLayoutY(255);

        TextField totalPriceField = new TextField();
        totalPriceField.setLayoutX(368);
        totalPriceField.setLayoutY(155);
        totalPriceField.setPromptText("Total will auto-calculate");
        totalPriceField.setEditable(false);

        Button submitButton = new Button("Submit");
        submitButton.setLayoutX(518);
        submitButton.setLayoutY(362);
        submitButton.setOnAction(e -> {
            try {
                String name = nameField.getText();
                String phone = phoneField.getText();
                String paymentMethod = paymentChoice.getValue();
                LocalDate checkin = checkinDate.getValue();
                LocalDate checkout = checkoutDate.getValue();

                if (name.isEmpty() || phone.isEmpty() || paymentMethod == null || checkin == null || checkout == null) {
                    showAlert("Error", "All fields must be filled.");
                    return;
                }

                long days = ChronoUnit.DAYS.between(checkin, checkout);
                if (days <= 0) {
                    showAlert("Error", "Check-out must be after check-in.");
                    return;
                }

                double totalPrice = days * roomPrice;
                totalPriceField.setText(String.valueOf(totalPrice));

                // Insert booking to DB
                try (Connection conn = DatabaseConnection.getConnection()) {
                    String insertSQL = "INSERT INTO booking (room_number, customer_name, phone_number, check_in_date, check_out_date, payment_method, total_price) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(insertSQL);
                    stmt.setInt(1, roomNumber);
                    stmt.setString(2, name);
                    stmt.setString(3, phone);
                    stmt.setDate(4, java.sql.Date.valueOf(checkin));
                    stmt.setDate(5, java.sql.Date.valueOf(checkout));
                    stmt.setString(6, paymentMethod);
                    stmt.setDouble(7, totalPrice);
                    stmt.executeUpdate();

                    // Update room status
                    String updateSQL = "UPDATE rooms SET status = 'booked' WHERE room_number = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
                    updateStmt.setInt(1, roomNumber);
                    updateStmt.executeUpdate();

                    showAlert("Success", "Room booked successfully!");
                }
            } catch (SQLException ex) {
                showAlert("Database Error", "Error saving booking: " + ex.getMessage());
            }
        });

        Button homeButton = new Button("Home");
        homeButton.setLayoutX(14);
        homeButton.setLayoutY(14);
        homeButton.setOnAction(e -> {
            HomePage home = new HomePage(stage);
            stage.setScene(home.getScene());
        });

        Button backtoRooms = new Button("Back");
        backtoRooms.setLayoutX(70);
        backtoRooms.setLayoutY(14);
        backtoRooms.setOnAction(e -> {
            RoomAvailability rooms = new RoomAvailability(stage);
            stage.setScene(rooms.getRoomAvailabilitScene());
        });

        root.getChildren().addAll(nameLabel, phoneLabel, paymentLabel, checkinLabel, checkoutLabel,
                nameField, phoneField, paymentChoice, checkinDate, checkoutDate, totalPriceField,
                submitButton, homeButton, backtoRooms);

        this.scene = new Scene(root, 643, 422);
        stage.setTitle("Room Booking");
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
}

