package tn.gymrat.model;

import java.time.LocalDate;

public class Subscription {
    private int id;
    private Client client;
    private Plan plan;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;

    public Subscription() {}

    public Subscription(int id, Client client, Plan plan, LocalDate startDate, LocalDate endDate, boolean active) {
        this.id = id;
        this.client = client;
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
