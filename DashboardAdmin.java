package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class DashboardAdmin {

    private final Scene scene;
    private TableView<Object[]> roomsTable = new TableView<>();

    public DashboardAdmin(Stage stage) {
        stage.setTitle("Admin Dashboard - Room Management");

        TableColumn<Object[], Integer> roomNumberCol = new TableColumn<>("Room Number");
        roomNumberCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[0]).asObject());

        TableColumn<Object[], String> roomTypeCol = new TableColumn<>("Room Type");
        roomTypeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));

        TableColumn<Object[], Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty((Double) data.getValue()[2]).asObject());

        roomsTable.getColumns().addAll(roomNumberCol, roomTypeCol, priceCol);

        Button updateButton = new Button("Update Price");
        updateButton.setOnAction(e -> updatePrice());

        Button registerReceptionistButton = new Button("Register Receptionist");
        registerReceptionistButton.setOnAction(e -> gotoRegistrationReceptionist(stage));

        Button roomAvailabilityButton = new Button("Room Availability");
        roomAvailabilityButton.setOnAction(e -> goToRoomAvailability(stage));

        Button homeButton = new Button("Home");
        homeButton.setOnAction(e -> gotoHome(stage));

        Button loginButton = new Button("Back");
        loginButton.setOnAction(e -> gotoLogin(stage));


        loadRooms();

        VBox vbox = new VBox(roomsTable, updateButton, registerReceptionistButton, roomAvailabilityButton, homeButton, loginButton);
        vbox.setStyle("-fx-background-color: #f5e1c0;");
        scene = new Scene(vbox, 650, 450);
        stage.setScene(scene);
    }

    private void loadRooms() {
        roomsTable.getItems().clear();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT room_number, room_type, price FROM rooms")) {

            while (rs.next()) {
                roomsTable.getItems().add(new Object[]{rs.getInt("room_number"), rs.getString("room_type"), rs.getDouble("price")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updatePrice() {
        Object[] selectedRoom = roomsTable.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            return;
        }

        int roomNumber = (Integer) selectedRoom[0];

        TextInputDialog dialog = new TextInputDialog(String.valueOf(selectedRoom[2]));
        dialog.setTitle("Update Price");
        dialog.setHeaderText("Enter new price for Room " + roomNumber);
        dialog.setContentText("New Price:");

        dialog.showAndWait().ifPresent(newPrice -> {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("UPDATE rooms SET price = ? WHERE room_number = ?")) {

                pstmt.setDouble(1, Double.parseDouble(newPrice));
                pstmt.setInt(2, roomNumber);
                pstmt.executeUpdate();
                loadRooms();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }

    private void gotoRegistrationReceptionist(Stage stage) {
        Registration_receptionist register = new Registration_receptionist(stage);
        stage.setScene(register.getScene());
    }

    private void goToRoomAvailability(Stage stage) {
        RoomAvailability roomAvailability = new RoomAvailability(stage);
        stage.setScene(roomAvailability.getRoomAvailabilitScene());
    }

    private void gotoHome(Stage stage) {
        HomePage homePage = new HomePage(stage);
        stage.setScene(homePage.getScene());
    }
    private void gotoLogin(Stage stage) {
        Login login = new Login(stage);
        stage.setScene(login.getScene());
    }
}


