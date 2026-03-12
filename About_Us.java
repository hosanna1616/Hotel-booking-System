package com.example.roommanagment_final;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class About_Us {
    private final Scene scene;

    public About_Us(Stage stage) {
        AnchorPane root = new AnchorPane();
        root.setPrefSize(625, 529);
        root.setStyle("-fx-background-color: #f5e1c0;");

        Label title = new Label("About Us - Thistle Hill Guest House");
        title.setLayoutX(38);
        title.setLayoutY(28);
        title.setPrefSize(472, 79);
        title.setFont(Font.font("System Bold Italic", 22));

        Label welcome = new Label("Welcome to Thistle Hill Guest House, where elegance\n"
                + "meets comfort in the heart of hospitality. We take pride in\n"
                + "providing a serene retreat for travelers, whether you're here for\n"
                + "business, relaxation, or adventure.");
        welcome.setLayoutX(61);
        welcome.setLayoutY(100);
        welcome.setPrefSize(501, 79);
        welcome.setFont(Font.font("Times New Roman Bold", 16));

        Label ourStory = new Label("Our Story");
        ourStory.setLayoutX(32);
        ourStory.setLayoutY(179);
        ourStory.setPrefSize(113, 43);
        ourStory.setFont(Font.font("System Bold Italic", 22));

        Label storyDescription = new Label("Thistle Hill Guest House was founded with a vision—to create\n"
                + "a place where guests can feel at home while enjoying the\n"
                + "sophistication of a luxury stay.");
        storyDescription.setLayoutX(61);
        storyDescription.setLayoutY(222);
        storyDescription.setPrefSize(455, 79);
        storyDescription.setFont(Font.font("Times New Roman Bold", 16));

        Label offer = new Label("What We Offer");
        offer.setLayoutX(32);
        offer.setLayoutY(301);
        offer.setPrefSize(133, 29);
        offer.setFont(Font.font("System Bold Italic", 16));

        Label accommodations = new Label("Elegant Accommodations – Thoughtfully designed rooms\n"
                + "with plush furnishings and modern conveniences.");
        accommodations.setLayoutX(61);
        accommodations.setLayoutY(323);
        accommodations.setFont(Font.font("Times New Roman Bold", 15));

        Label location = new Label("Prime Location – Situated near key attractions for a\n"
                + "memorable stay.");
        location.setLayoutX(61);
        location.setLayoutY(360);
        location.setFont(Font.font("Times New Roman Bold", 15));

        Label whyChooseUs = new Label("Why Choose Us?");
        whyChooseUs.setLayoutX(32);
        whyChooseUs.setLayoutY(397);
        whyChooseUs.setFont(Font.font("System Bold Italic", 19));

        Label experience = new Label("At Thistle Hill Guest House, every detail is curated to create an\n"
                + "unforgettable experience. From our warm hospitality to our\n"
                + "refined atmosphere, we strive to be the perfect destination\n"
                + "for your journey.");
        experience.setLayoutX(61);
        experience.setLayoutY(425);
        experience.setFont(Font.font("Times New Roman Bold", 16));

        Button homeButton = new Button("Home");
        homeButton.setLayoutX(12);
        homeButton.setLayoutY(14);
        homeButton.setOnAction(e -> goToHomePage(stage));

        root.getChildren().addAll(title, welcome, ourStory, storyDescription, offer, accommodations,
                location, whyChooseUs, experience, homeButton);

        scene = new Scene(root);
    }

    public Scene getScene() {
        return scene;
    }

    private void goToHomePage(Stage stage) {
        HomePage homePage = new HomePage(stage);
        stage.setScene(homePage.getScene());
    }
}

