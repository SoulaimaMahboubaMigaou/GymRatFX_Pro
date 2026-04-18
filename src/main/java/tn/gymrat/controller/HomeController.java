package tn.gymrat.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import tn.gymrat.dao.ClientDao;
import tn.gymrat.exception.DataAccessException;
import tn.gymrat.model.Subscription;
import tn.gymrat.service.SubscriptionService;
import tn.gymrat.util.AlertUtil;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class HomeController {

    @FXML private Label totalClientsLabel;
    @FXML private Label activeSubsLabel;
    @FXML private Label expiringSoonLabel;
    @FXML private Label revenueLabel;

    @FXML private TableView<Subscription> expiringTable;
    @FXML private TableColumn<Subscription, String> colClient;
    @FXML private TableColumn<Subscription, String> colPlan;
    @FXML private TableColumn<Subscription, String> colEnd;
    @FXML private TableColumn<Subscription, String> colDays;

    private final ClientDao clientDao = new ClientDao();
    private final SubscriptionService subService = new SubscriptionService();

    @FXML
    private void initialize() {
        colClient.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClient().getClientCode() + " - " + d.getValue().getClient().getFullName()));
        colPlan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlan().getName()));
        colEnd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndDate().toString()));
        colDays.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(ChronoUnit.DAYS.between(LocalDate.now(), d.getValue().getEndDate()))));

        refresh();
    }

    @FXML
    private void onRefresh() {
        refresh();
    }

    private void refresh() {
        try {
            int totalClients = clientDao.findAll().size(); 
            int activeSubs = subService.countActive();
            double revenue = subService.sumActiveRevenue();

 
            List<Subscription> all = subService.loadAll();
            LocalDate now = LocalDate.now();
            List<Subscription> expiring = all.stream()
                    .filter(Subscription::isActive)
                    .filter(s -> !s.getEndDate().isBefore(now))
                    .filter(s -> ChronoUnit.DAYS.between(now, s.getEndDate()) <= 7)
                    .sorted((a,b) -> a.getEndDate().compareTo(b.getEndDate()))
                    .collect(Collectors.toList());

            totalClientsLabel.setText(String.valueOf(totalClients));
            activeSubsLabel.setText(String.valueOf(activeSubs));
            expiringSoonLabel.setText(String.valueOf(expiring.size()));
            revenueLabel.setText(String.format("%.2f DT", revenue));

            expiringTable.setItems(FXCollections.observableArrayList(expiring));

        } catch (DataAccessException ex) {
            AlertUtil.error("Dashboard", "BD", ex.getMessage());
        }
    }
}
