package tn.gymrat.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import tn.gymrat.MainApp;
import tn.gymrat.exception.AuthException;
import tn.gymrat.exception.ValidationException;
import tn.gymrat.service.AuthService;
import tn.gymrat.util.AlertUtil;

public class LoginController {

    @FXML private PasswordField codeField;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin(ActionEvent e) {
        try {
            authService.loginWithCode(codeField.getText());

            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/tn/gymrat/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(MainApp.class.getResource("/tn/gymrat/view/styles.css").toExternalForm());

            Stage stage = (Stage) codeField.getScene().getWindow();
            
            stage.setTitle("GymRat Desktop App");
            stage.setResizable(true);
            stage.setScene(scene);
           
            stage.centerOnScreen();

        } catch (ValidationException | AuthException ex) {
            AlertUtil.warn("Login", "Accès refusé", ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            AlertUtil.error("Login", "Erreur", ex.getMessage());
        }
    }
}
