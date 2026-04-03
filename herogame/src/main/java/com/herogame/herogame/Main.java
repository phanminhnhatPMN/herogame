package com.herogame.herogame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("player-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 980, 560);
        stage.setTitle("Hero Game");
        stage.setScene(scene);
        stage.show();
    }
}
