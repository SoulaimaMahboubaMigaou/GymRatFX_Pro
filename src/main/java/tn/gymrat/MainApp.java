package tn.gymrat;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import tn.gymrat.util.AlertUtil;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/tn/gymrat/view/login.fxml"));
        Scene scene = new Scene(loader.load(), 420, 320);
        scene.getStylesheets().add(MainApp.class.getResource("/tn/gymrat/view/styles.css").toExternalForm());
        stage.setTitle("GymRat Desktop App - Login");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            AlertUtil.error("Erreur inattendue", e.getClass().getSimpleName(), e.getMessage());
        });
        launch(args);
    }
}
