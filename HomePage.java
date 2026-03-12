package com.example.roommanagment_final;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class HomePage {
    private Stage primaryStage;
    private Scene scene;

    public HomePage(Stage stage) {
        this.primaryStage = stage;

        AnchorPane root = new AnchorPane();
        root.setPrefSize(642, 424);
        root.setStyle("-fx-background-color: #f5e1c0; -fx-border-color: black; -fx-border-width: 3px;");

        // Hotel Image
        ImageView hotelImage = new ImageView();
        hotelImage.setFitHeight(201);
        hotelImage.setFitWidth(371);
        hotelImage.setLayoutX(152);
        hotelImage.setLayoutY(36);
        hotelImage.setPickOnBounds(true);
        hotelImage.setPreserveRatio(true);
        hotelImage.setImage(new Image("file:/C:/Users/hp/Desktop/javaass/rooms%20image/Thistile%20hill.png"));


        // Welcome Label
        Label welcomeLabel = new Label("Indulge, Relax, Enjoy. Your comfort is our priority!");
        welcomeLabel.setLayoutX(113);
        welcomeLabel.setLayoutY(237);
        welcomeLabel.setPrefHeight(35);
        welcomeLabel.setPrefWidth(451);
        welcomeLabel.setStyle("-fx-text-fill: #6a1313;");
        welcomeLabel.setFont(new Font("Bernard MT Condensed", 22));

        // Room Availability Button
        Button availabilityButton = new Button("Room availability/ price");
        availabilityButton.setLayoutX(46);
        availabilityButton.setLayoutY(341);
        availabilityButton.setStyle("-fx-border-color: black; -fx-border-radius: 10px;");
        availabilityButton.setFont(new Font("Book Antiqua Bold", 14));
        availabilityButton.setOnAction(e -> goToRoomAvailability());

        // Staff Login Button
        Button staffLoginButton = new Button("Login for staffs");
        staffLoginButton.setLayoutX(46);
        staffLoginButton.setLayoutY(302);
        staffLoginButton.setStyle("-fx-border-color: black; -fx-border-radius: 10px;");
        staffLoginButton.setFont(new Font("Book Antiqua Bold", 14));
        staffLoginButton.setOnAction(e -> goToLogin());

        // About Us Button
        Button aboutUsButton = new Button("About us");
        aboutUsButton.setLayoutX(455);
        aboutUsButton.setLayoutY(380);
        aboutUsButton.setFont(new Font("Book Antiqua Bold", 14));
        aboutUsButton.setOnAction(e -> goToAbout_Us(stage));

        // Contact Button
        Button contactButton = new Button("Contact");
        contactButton.setLayoutX(540);
        contactButton.setLayoutY(380);
        contactButton.setFont(new Font("Book Antiqua Bold Italic", 14));
        contactButton.setOnAction(e -> goToContact(stage));

        // Add everything to AnchorPane
        root.getChildren().addAll(hotelImage, welcomeLabel, availabilityButton, staffLoginButton, aboutUsButton, contactButton);

        // Create the scene
        scene = new Scene(root);
        stage.setTitle("Home page");
    }

    public Scene getScene() {
        return scene;
    }



    private void goToRoomAvailability() {
        // When you click the "Room availability/price" button, go to RoomAvailability page
        RoomAvailability roomavailable = new RoomAvailability(primaryStage);
        primaryStage.setScene(roomavailable.getRoomAvailabilitScene());
    }
    private void goToLogin() {
        // When you click the "Room availability/price" button, go to RoomAvailability page
        Login login = new Login(primaryStage);
        primaryStage.setScene(login.getScene());
    }

    public void goToAbout_Us(Stage stage) {
        About_Us aboutUsPage = new About_Us(stage);
        stage.setScene(aboutUsPage.getScene());
    }

    public void goToContact(Stage stage) {
        Contact contactPage = new Contact(stage);
        stage.setScene(contactPage.getScene()); // Switch to Contact Page
    }




}
