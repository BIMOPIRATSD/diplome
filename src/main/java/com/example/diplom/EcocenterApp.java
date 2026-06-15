package com.example.diplom;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.config.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class EcocenterApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseInitializer.initialize();
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("login.fxml"));
        Scene scene = new Scene(loader.load(), 480, 400);
        scene.getStylesheets().add(
                getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("ЭкоЦентр — Приём и переработка вторсырья");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.close();
    }
}
