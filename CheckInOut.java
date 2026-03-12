package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.*;

public class CheckInOut {

    private final Scene scene;

    public CheckInOut(Stage stage) {
        AnchorPane root = new AnchorPane();
        root.setPrefSize(582, 308);
        root.setStyle("-fx-background-color: #f5e1c0;");

        Label searchLabel = new Label("Search by booking_id");
        searchLabel.setFont(new Font("System Bold", 15));
        searchLabel.setLayoutX(58);
        searchLabel.setLayoutY(83);

        TextField searchBookingIdField = new TextField();
        searchBookingIdField.setLayoutX(226);
        searchBookingIdField.setLayoutY(81);
        searchBookingIdField.setPrefSize(205, 25);

        Button checkInButton = new Button("Check in");
        checkInButton.setLayoutX(62);
        checkInButton.setLayoutY(154);

        Button checkOutButton = new Button("Check out");
        checkOutButton.setLayoutX(58);
        checkOutButton.setLayoutY(199);

        Button cancelBookingButton = new Button("Cancel booking");
        cancelBookingButton.setLayoutX(58);
        cancelBookingButton.setLayoutY(242);

        Button homeButton = new Button("Home");
        homeButton.setLayoutX(14);
        homeButton.setLayoutY(14);
        homeButton.setOnAction(e -> {
            HomePage homePage = new HomePage(stage);
            stage.setScene(homePage.getScene());
        });

        //back to receptionist dashboard
        Button backButton = new Button("Back");
        backButton.setLayoutX(70);
        backButton.setLayoutY(14);
        backButton.setOnAction(e -> {
            DashboardReceptionist receptionistPage = new DashboardReceptionist(stage);
            stage.setScene(receptionistPage.getScene());
        });

        //handle searching
        Button searchButton = new Button("Search");
        searchButton.setLayoutX(440);
        searchButton.setLayoutY(81);
        searchButton.setOnAction(e -> {
            String bookingIdText = searchBookingIdField.getText();
            if (bookingIdText.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a booking ID.");
                return;
            }

            try {
                int bookingId = Integer.parseInt(bookingIdText);

                try (Connection conn = DatabaseConnection.getConnection()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "SELECT * FROM booking WHERE booking_id = ?"
                    );
                    stmt.setInt(1, bookingId);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        showAlert(Alert.AlertType.INFORMATION, "Booking Found", "Booking ID " + bookingId + " is found.");
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Booking Not Found", "Booking ID " + bookingId + " is not found.");
                    }

                } catch (SQLException ex) {
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to search booking.\n" + ex.getMessage());
                    ex.printStackTrace();
                }

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", "Booking ID must be a number.");
            }
        });

        // Handle Check In
        checkInButton.setOnAction(e -> {
            String bookingIdText = searchBookingIdField.getText();
            if (!bookingIdText.isEmpty()) {
                try {
                    int bookingId = Integer.parseInt(bookingIdText);
                    if (bookingExists(bookingId)) {
                        updateCheckInOut(bookingId, "Checked in");
                       // showAlert(Alert.AlertType.INFORMATION, "Success", "Check-in successful for Booking ID: " + bookingId);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Booking ID not found.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Booking ID must be a number.");
                }
            }
        });

        // Handle Check Out
        checkOutButton.setOnAction(e -> {
            String bookingIdText = searchBookingIdField.getText();
            if (!bookingIdText.isEmpty()) {
                try {
                    int bookingId = Integer.parseInt(bookingIdText);
                    if (bookingExists(bookingId)) {
                        updateCheckInOut(bookingId, "Checked out");
                        setRoomStatusByBooking(bookingId, "available");
                       // showAlert(Alert.AlertType.INFORMATION, "Success", "Check-out successful for Booking ID: " + bookingId);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Booking ID not found.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Booking ID must be a number.");
                }
            }
        });

        // Handle Cancel Booking
        cancelBookingButton.setOnAction(e -> {
            String bookingIdText = searchBookingIdField.getText();
            if (!bookingIdText.isEmpty()) {
                try {
                    int bookingId = Integer.parseInt(bookingIdText);
                    if (bookingExists(bookingId)) {
                        updateCheckInOut(bookingId, "Canceled");
                        setRoomStatusByBooking(bookingId, "available");
                        //deleteBooking(bookingId);
                        //showAlert(Alert.AlertType.INFORMATION, "Canceled", "Booking canceled and room is now available.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Booking ID not found.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Booking ID must be a number.");
                }
            }
        });

        root.getChildren().addAll(searchLabel, searchBookingIdField, checkInButton,
                checkOutButton, cancelBookingButton, homeButton,backButton, searchButton);

        this.scene = new Scene(root, 585, 310);
        stage.setScene(scene);
        stage.setTitle("Hotel Check-In/Out");
        stage.show();
    }

    public Scene getScene() {
        return scene;
    }

    private boolean bookingExists(int bookingId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM booking WHERE booking_id = ?");
            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not verify booking.");
            return false;
        }
    }

    private String getBookingStatus(int bookingId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT book_status FROM check_In_Ou WHERE booking_id = ? ORDER BY id DESC LIMIT 1")) {

            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("book_status");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not retrieve booking status.");
        }
        return null; // If no status is found, return null
    }

    private void updateCheckInOut(int bookingId, String newStatus) {
        String currentStatus = getBookingStatus(bookingId);

        // Prevent check-in if the booking was checked out or canceled
        if (currentStatus != null && ("Checked out".equalsIgnoreCase(currentStatus) || "Canceled".equalsIgnoreCase(currentStatus))) {
            showAlert(Alert.AlertType.ERROR, "Error", "This customer has already checked out or canceled the booking.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO check_In_Ou (booking_id, book_status) VALUES (?, ?)")) {

            stmt.setInt(1, bookingId);
            stmt.setString(2, newStatus);
            stmt.executeUpdate();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Booking status updated to: " + newStatus);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not update check-in/out status.");
            e.printStackTrace();
        }
    }




    private void setRoomStatusByBooking(int bookingId, String newStatus) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement getRoomStmt = conn.prepareStatement("SELECT room_number FROM booking WHERE booking_id = ?");
            getRoomStmt.setInt(1, bookingId);
            ResultSet rs = getRoomStmt.executeQuery();
            if (rs.next()) {
                int roomNumber = rs.getInt("room_number");
                PreparedStatement updateRoomStmt = conn.prepareStatement("UPDATE rooms SET status = ? WHERE room_number = ?");
                updateRoomStmt.setString(1, newStatus);
                updateRoomStmt.setInt(2, roomNumber);
                updateRoomStmt.executeUpdate();
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not update room status.");
        }
    }


    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}



