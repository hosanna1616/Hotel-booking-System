package com.example.roommanagment_final;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create an instance of HomePage and start the app with that page
        HomePage homePage = new HomePage(primaryStage);
        primaryStage.setScene(homePage.getScene());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
