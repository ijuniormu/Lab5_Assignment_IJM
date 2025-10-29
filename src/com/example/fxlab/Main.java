package com.example.fxlab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // If this prints null, your resources root/path is wrong:
        System.out.println(getClass().getResource("/views/MainView.fxml"));

        Parent root = FXMLLoader.load(getClass().getResource("/views/MainView.fxml"));
        Scene scene = new Scene(root, 900, 640);
        scene.getStylesheets().add(getClass().getResource("/views/application.css").toExternalForm());
        stage.setTitle("ShowBorderPane");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
