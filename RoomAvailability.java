package com.example.roommanagment_final;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomAvailability {

    private Stage stage;

    public RoomAvailability(Stage stage) {
        this.stage = stage;
    }

    public Scene getRoomAvailabilitScene() {
        VBox contentBox = new VBox(10);
        contentBox.setPadding(new Insets(10));
        contentBox.setStyle("-fx-background-color: #f5e1c0;");

        // Header
        HBox header = new HBox(20);
        Button homeButton = new Button("Home");
        Text welcomeText = new Text("Select from our rooms and find your ideal stay.");
        welcomeText.setFont(Font.font("Colonna MT", 26));
        welcomeText.setFill(Color.DARKRED);
        header.getChildren().addAll(homeButton, welcomeText);
        homeButton.setOnAction(e -> goToHomePage(stage));

        contentBox.getChildren().add(header);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT * FROM rooms";
            PreparedStatement pst = conn.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int roomNumber = rs.getInt("room_number");
                String roomType = rs.getString("room_type");
                String description = rs.getString("description");
                double price = rs.getDouble("price");
                String status = rs.getString("status");

                String imagePath = getImagePath(roomType);

                // Create Book button
                Button bookButton = new Button("Book this room");
                if (status.equalsIgnoreCase("booked")) {
                    bookButton.setDisable(true);
                    bookButton.setText("Already Booked");
                } else {
                    bookButton.setOnAction(e -> {
                        RoomBooking bookingPage = new RoomBooking(stage, roomNumber, price);
                        stage.setScene(bookingPage.getScene());
                    });
                }

                VBox roomBox = createRoom(roomType, description, imagePath, price, status, bookButton);
                contentBox.getChildren().add(roomBox);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(575);
        scrollPane.setPrefWidth(715);
        scrollPane.setPannable(true);

        return new Scene(scrollPane, 715, 575);

    }

    private VBox createRoom(String roomName, String description, String imagePath, double price, String status, Button bookButton) {
        HBox roomBox = new HBox(20);
        ImageView roomImage = new ImageView(new Image(imagePath));
        roomImage.setFitWidth(300);
        roomImage.setFitHeight(160);

        VBox roomDetails = new VBox(5);
        Text nameText = new Text(roomName);
        nameText.setFont(Font.font("Bodoni MT Condensed Bold", 30));
        nameText.setFill(Color.DARKRED);

        Text descText = new Text(description);
        descText.setFont(Font.font("Bodoni MT Condensed", 21));

        Label priceLabel = new Label("Price: " + price + " ETB");
        priceLabel.setFont(Font.font("System Bold", 14));

        HBox availabilityBox = new HBox(10);
        Label statusLabel = new Label("Status: ");
        statusLabel.setFont(Font.font("System Bold", 14));
        Label availability = new Label(status.equalsIgnoreCase("available") ? "Available" : "Booked");
        availability.setTextFill(status.equalsIgnoreCase("available") ? Color.GREEN : Color.RED);
        availability.setFont(Font.font("System Bold", 15));

        availabilityBox.getChildren().addAll(statusLabel, availability, bookButton);
        roomDetails.getChildren().addAll(nameText, descText, priceLabel, availabilityBox);
        roomBox.getChildren().addAll(roomImage, roomDetails);

        return new VBox(roomBox);
    }

    private String getImagePath(String roomType) {
        switch (roomType.toLowerCase()) {
            case "single room":
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/single room(one bed for adult).jpg";
            case "double room":
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/Double Room.jpg";
            case "standard twin room":
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/standard twin room 2.jpg";
            case "deluxe room":
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/deluxe room.jpg";
            case "executive room":
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/Executive Room.jpg";
            default:
                return "file:/C:/Users/hp/Desktop/javaass/rooms image/default.jpg";
        }
    }
    private void goToHomePage(Stage stage) {
        HomePage homePage = new HomePage(stage);  // Make sure you pass stage properly in HomePage constructor
        stage.setScene(homePage.getScene());
    }
}




