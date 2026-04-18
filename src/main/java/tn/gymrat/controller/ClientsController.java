package tn.gymrat.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import javafx.scene.control.*;

import tn.gymrat.exception.DataAccessException;
import tn.gymrat.exception.ValidationException;
import tn.gymrat.model.Client;
import tn.gymrat.service.ClientService;
import tn.gymrat.util.AlertUtil;
import tn.gymrat.util.CsvUtil;

import java.io.File;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ClientsController {

    @FXML private TableView<Client> table;
    @FXML private TableColumn<Client, String> colCode;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, String> colEmail;

    @FXML private TextField searchField;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;

    private final ClientService service = new ClientService();
    private final ObservableList<Client> master = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClientCode()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFullName()));
        colPhone.setCellValueFactory(d -> new SimpleStringProperty(nullSafe(d.getValue().getPhone())));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(nullSafe(d.getValue().getEmail())));

        table.setItems(master);

        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilter(newV));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldC, c) -> {
            if (c != null) {
                firstNameField.setText(c.getFirstName());
                lastNameField.setText(c.getLastName());
                phoneField.setText(c.getPhone());
                emailField.setText(c.getEmail());
            }
        });

        reload();
    }

    private String nullSafe(String s) { return s == null ? "" : s; }

    private void reload() {
        try {
            List<Client> all = service.loadAll();
            master.setAll(all);
            applyFilter(searchField.getText());
        } catch (DataAccessException ex) {
            AlertUtil.error("Clients", "BD", ex.getMessage());
        }
    }

    private void applyFilter(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            table.setItems(master);
            return;
        }

        List<Client> filtered = master.stream()
                .filter(c -> (c.getClientCode() != null && c.getClientCode().toLowerCase(Locale.ROOT).contains(q))
                        || (c.getFullName() != null && c.getFullName().toLowerCase(Locale.ROOT).contains(q))
                        || (c.getPhone() != null && c.getPhone().toLowerCase(Locale.ROOT).contains(q)))
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void onAdd() {
        try {
            Client c = service.create(firstNameField.getText(), lastNameField.getText(), phoneField.getText(), emailField.getText());
            master.add(0, c);
            table.getSelectionModel().select(c);
            AlertUtil.info("Clients", "Ajout", "Client ajouté: " + c.getClientCode());
        } catch (ValidationException ex) {
            AlertUtil.warn("Clients", "Validation", ex.getMessage());
        } catch (DataAccessException ex) {
            AlertUtil.error("Clients", "BD", ex.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Clients", "Sélection", "Sélectionnez un client.");
            return;
        }
        try {
            selected.setFirstName(firstNameField.getText());
            selected.setLastName(lastNameField.getText());
            selected.setPhone(phoneField.getText());
            selected.setEmail(emailField.getText());
            service.update(selected);
            table.refresh();
            AlertUtil.info("Clients", "Modification", "Client modifié.");
        } catch (ValidationException ex) {
            AlertUtil.warn("Clients", "Validation", ex.getMessage());
        } catch (DataAccessException ex) {
            AlertUtil.error("Clients", "BD", ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Clients", "Sélection", "Sélectionnez un client.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Suppression");
        confirm.setHeaderText("Supprimer le client ?");
        confirm.setContentText(selected.getClientCode() + " - " + selected.getFullName());

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    service.delete(selected);
                    master.remove(selected);
                } catch (DataAccessException ex) {
                    AlertUtil.error("Clients", "BD", ex.getMessage());
                }
            }
        });
    }

    @FXML
    private void onExportCsv() {
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Exporter Clients (CSV)");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
            fc.setInitialFileName("clients.csv");
            File file = fc.showSaveDialog(table.getScene().getWindow());
            if (file == null) return;

            DateTimeFormatter dt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            CsvUtil.export(
                    Path.of(file.getAbsolutePath()),
                    master,
                    List.of("code", "prenom", "nom", "tel", "email", "created_at"),
                    List.of(
                            Client::getClientCode,
                            Client::getFirstName,
                            Client::getLastName,
                            c -> nullSafe(c.getPhone()),
                            c -> nullSafe(c.getEmail()),
                            c -> c.getCreatedAt() == null ? "" : dt.format(c.getCreatedAt())
                    )
            );

            AlertUtil.info("Export", "OK", "Fichier créé: " + file.getAbsolutePath());
        } catch (Exception ex) {
            AlertUtil.error("Export", "Erreur", ex.getMessage());
        }
    }

    @FXML
    private void onRefresh() {
        reload();
    }
}
