package tn.gymrat.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;

import tn.gymrat.exception.AuthException;
import tn.gymrat.service.AuthService;
import tn.gymrat.util.AlertUtil;

public class SettingsController {

    @FXML private PasswordField oldCodeField;
    @FXML private PasswordField newCodeField;
    @FXML private PasswordField confirmCodeField;

    private final AuthService auth = new AuthService();

    @FXML
    private void onChangeCode() {
        try {
            auth.changeCode(oldCodeField.getText(), newCodeField.getText(), confirmCodeField.getText());
            oldCodeField.clear();
            newCodeField.clear();
            confirmCodeField.clear();
            AlertUtil.info("Paramètres", "OK", "Code admin changé avec succès.");
        } catch (AuthException ex) {
            AlertUtil.warn("Paramètres", "Refusé", ex.getMessage());
        } catch (Exception ex) {
            AlertUtil.error("Paramètres", "Erreur", ex.getMessage());
        }
    }
}
