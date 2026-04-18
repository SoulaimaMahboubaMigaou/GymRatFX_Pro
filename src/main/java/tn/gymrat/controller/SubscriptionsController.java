package tn.gymrat.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import javafx.scene.control.*;

import tn.gymrat.exception.DataAccessException;
import tn.gymrat.model.Client;
import tn.gymrat.model.Plan;
import tn.gymrat.model.Subscription;
import tn.gymrat.service.ClientService;
import tn.gymrat.service.SubscriptionService;
import tn.gymrat.util.AlertUtil;
import tn.gymrat.util.CsvUtil;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class SubscriptionsController {

    @FXML private ComboBox<Client> clientBox;
    @FXML private ComboBox<Plan> planBox;
    @FXML private DatePicker startDatePicker;

    @FXML private Label endDateLabel;
    @FXML private Label expiringLabel;

    @FXML private TableView<Subscription> table;
    @FXML private TableColumn<Subscription, String> colClient;
    @FXML private TableColumn<Subscription, String> colPlan;
    @FXML private TableColumn<Subscription, String> colStart;
    @FXML private TableColumn<Subscription, String> colEnd;
    @FXML private TableColumn<Subscription, String> colActive;

    private final ClientService clientService = new ClientService();
    private final SubscriptionService service = new SubscriptionService();

    private final ObservableList<Subscription> subs = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colClient.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClient().getClientCode() + " - " + d.getValue().getClient().getFullName()));
        colPlan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlan().getName()));
        colStart.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStartDate().toString()));
        colEnd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndDate().toString()));
        colActive.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isActive() ? "Oui" : "Non"));
        table.setItems(subs);

        clientBox.setItems(FXCollections.observableArrayList(clientService.loadAll()));
        planBox.setItems(FXCollections.observableArrayList(service.loadPlans()));
        startDatePicker.setValue(LocalDate.now());

        planBox.valueProperty().addListener((obs, o, plan) -> computeEndDate());
        startDatePicker.valueProperty().addListener((obs, o, d) -> computeEndDate());

        clientBox.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getClientCode() + " - " + item.getFullName());
            }
        });
        clientBox.setButtonCell(clientBox.getCellFactory().call(null));

        reload();
        computeEndDate();
    }

    private void computeEndDate() {
        Plan plan = planBox.getValue();
        LocalDate start = startDatePicker.getValue();
        if (plan == null || start == null) {
            endDateLabel.setText("-");
            return;
        }
        endDateLabel.setText(start.plusMonths(plan.getDurationMonths()).toString());
    }

    private void reload() {
        try {
            subs.setAll(service.loadAll());
            updateExpiringStats();
        } catch (DataAccessException ex) {
            AlertUtil.error("Abonnements", "BD", ex.getMessage());
        }
    }

    private void updateExpiringStats() {
        LocalDate now = LocalDate.now();
        long count = subs.stream()
                .filter(Subscription::isActive)
                .filter(s -> !s.getEndDate().isBefore(now))
                .filter(s -> ChronoUnit.DAYS.between(now, s.getEndDate()) <= 7)
                .count();
        expiringLabel.setText(count + " abonnement(s) expirent dans 7 jours");
    }

    @FXML
    private void onCreate() {
        try {
            Subscription s = service.create(clientBox.getValue(), planBox.getValue(), startDatePicker.getValue());
            subs.add(0, s);
            updateExpiringStats();
            AlertUtil.info("Abonnements", "Ajout", "Abonnement créé (fin: " + s.getEndDate() + ")");
        } catch (Exception ex) {
            AlertUtil.warn("Abonnements", "Erreur", ex.getMessage());
        }
    }

    @FXML
    private void onToggleActive() {
        Subscription selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Abonnements", "Sélection", "Sélectionnez un abonnement.");
            return;
        }
        try {
            service.setActive(selected, !selected.isActive());
            table.refresh();
            updateExpiringStats();
        } catch (DataAccessException ex) {
            AlertUtil.error("Abonnements", "BD", ex.getMessage());
        }
    }

    @FXML
    private void onExportCsv() {
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Exporter Abonnements (CSV)");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
            fc.setInitialFileName("abonnements.csv");
            File file = fc.showSaveDialog(table.getScene().getWindow());
            if (file == null) return;

            CsvUtil.export(
                    Path.of(file.getAbsolutePath()),
                    subs,
                    List.of("client_code", "client_nom", "plan", "start_date", "end_date", "active"),
                    List.of(
                            s -> s.getClient().getClientCode(),
                            s -> s.getClient().getFullName(),
                            s -> s.getPlan().getName(),
                            s -> s.getStartDate().toString(),
                            s -> s.getEndDate().toString(),
                            s -> s.isActive() ? "1" : "0"
                    )
            );

            AlertUtil.info("Export", "OK", "Fichier créé: " + file.getAbsolutePath());
        } catch (Exception ex) {
            AlertUtil.error("Export", "Erreur", ex.getMessage());
        }
    }

    @FXML
    private void onRefresh() {
        clientBox.setItems(FXCollections.observableArrayList(clientService.loadAll()));
        subs.setAll(service.loadAll());
        updateExpiringStats();
    }
}
