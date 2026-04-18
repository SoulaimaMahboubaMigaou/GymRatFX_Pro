package tn.gymrat.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;

public final class AlertUtil {
    private AlertUtil() {}

    public static void info(String title, String header, String content) {
        show(Alert.AlertType.INFORMATION, title, header, content);
    }

    public static void warn(String title, String header, String content) {
        show(Alert.AlertType.WARNING, title, header, content);
    }

    public static void error(String title, String header, String content) {
        show(Alert.AlertType.ERROR, title, header, content);
    }

    private static void show(Alert.AlertType type, String title, String header, String content) {
        Platform.runLater(() -> {
            Alert a = new Alert(type);
            a.setTitle(title);
            a.setHeaderText(header);
            a.setContentText(content);
            a.showAndWait();
        });
    }
}
