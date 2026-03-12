package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class DashboardReceptionist {

    private final Scene scene;
    private TableView<Object[]> table = new TableView<>();

    public DashboardReceptionist(Stage stage) {
        stage.setTitle("Receptionist Dashboard - Room Management");

        // Table columns
        TableColumn<Object[], Integer> bookingIdCol = new TableColumn<>("Booking ID");
        bookingIdCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[0]).asObject());

        TableColumn<Object[], Integer> roomNumberCol = new TableColumn<>("Room Number");
        roomNumberCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[1]).asObject());

        TableColumn<Object[], String> customerNameCol = new TableColumn<>("Customer Name");
        customerNameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[2]));

        TableColumn<Object[], String> phoneNumberCol = new TableColumn<>("Phone Number");
        phoneNumberCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[3]));

        TableColumn<Object[], String> checkInCol = new TableColumn<>("Check-In Date");
        checkInCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[4]));

        TableColumn<Object[], String> checkOutCol = new TableColumn<>("Check-Out Date");
        checkOutCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[5]));

        TableColumn<Object[], String> paymentMethodCol = new TableColumn<>("Payment Method");
        paymentMethodCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[6]));

        TableColumn<Object[], Double> totalPriceCol = new TableColumn<>("Total Price");
        totalPriceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty((Double) data.getValue()[7]).asObject());

        TableColumn<Object[], String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[8]));

        table.getColumns().addAll(bookingIdCol, roomNumberCol, customerNameCol, phoneNumberCol, checkInCol, checkOutCol, paymentMethodCol, totalPriceCol, statusCol);

        // Buttons
        Button roomAvailabilityButton = new Button("Room Availability");
        roomAvailabilityButton.setOnAction(e -> goToRoomAvailability(stage));

        Button checkInOutButton = new Button("Check In/Out");
        checkInOutButton.setOnAction(e -> goToCheckInOut(stage));

        Button homeButton = new Button("Home");
        homeButton.setOnAction(e -> goToHome(stage));

        Button loginButton = new Button("Back");  //back to login page
        loginButton.setOnAction(e -> goToLogin(stage));

        loadBookings();

        VBox vbox = new VBox(table, roomAvailabilityButton, checkInOutButton, homeButton,loginButton );
        vbox.setStyle("-fx-background-color: #f5e1c0;"); // Set background color

        scene = new Scene(vbox, 900, 500);
        stage.setScene(scene);
    }

    private void loadBookings() {
        table.getItems().clear();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT b.booking_id, b.room_number, b.customer_name, b.phone_number, b.check_in_date, b.check_out_date, b.payment_method, b.total_price, IFNULL(c.book_status, '') AS status FROM booking b LEFT JOIN check_In_Ou c ON b.booking_id = c.booking_id")) {

            while (rs.next()) {
                table.getItems().add(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getInt("room_number"),
                        rs.getString("customer_name"),
                        rs.getString("phone_number"),
                        rs.getString("check_in_date"),
                        rs.getString("check_out_date"),
                        rs.getString("payment_method"),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void goToRoomAvailability(Stage stage) {
        RoomAvailability roomAvailability = new RoomAvailability(stage);
        stage.setScene(roomAvailability.getRoomAvailabilitScene());
    }

    private void goToCheckInOut(Stage stage) {
        CheckInOut checkInOutPage = new CheckInOut(stage);
        stage.setScene(checkInOutPage.getScene());
    }

    private void goToHome(Stage stage) {
        HomePage homePage = new HomePage(stage);
        stage.setScene(homePage.getScene());
    }

    private void goToLogin(Stage stage) {
        Login login = new Login(stage);
        stage.setScene(login.getScene());
    }

    public Scene getScene() {
        return scene;
    }
}
