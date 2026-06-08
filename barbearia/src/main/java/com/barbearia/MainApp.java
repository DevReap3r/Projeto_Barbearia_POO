package com.barbearia;

import com.barbearia.util.ConnectionFactory;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        ConnectionFactory.inicializarBanco();

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/barbearia/fxml/MainLayout.fxml"));
        BorderPane root = loader.load();

        Scene scene = new Scene(root, 1020, 660);
        scene.getStylesheets().add(
            getClass().getResource("/com/barbearia/css/styles.css").toExternalForm());

        stage.setTitle("Barbearia");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    public static void main(String[] args) { launch(args); }
}
