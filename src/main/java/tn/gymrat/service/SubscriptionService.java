package tn.gymrat.service;

import tn.gymrat.dao.PlanDao;
import tn.gymrat.dao.SubscriptionDao;
import tn.gymrat.model.Client;
import tn.gymrat.model.Plan;
import tn.gymrat.model.Subscription;

import java.time.LocalDate;
import java.util.List;

public class SubscriptionService {
    private final PlanDao planDao = new PlanDao();
    private final SubscriptionDao subDao = new SubscriptionDao();

    public List<Plan> loadPlans() {
        return planDao.findAll();
    }

    public List<Subscription> loadAll() {
        return subDao.findAllWithJoins();
    }

    public Subscription create(Client client, Plan plan, LocalDate start) {
        if (client == null) throw new IllegalArgumentException("Client obligatoire");
        if (plan == null) throw new IllegalArgumentException("Plan obligatoire");
        if (start == null) throw new IllegalArgumentException("Date début obligatoire");

        LocalDate end = start.plusMonths(plan.getDurationMonths());

        Subscription s = new Subscription();
        s.setClient(client);
        s.setPlan(plan);
        s.setStartDate(start);
        s.setEndDate(end);
        s.setActive(true);

        subDao.insert(s);
        return s;
    }

    public void setActive(Subscription s, boolean active) {
        subDao.setActive(s.getId(), active);
        s.setActive(active);
    }

    public int countActive() { return subDao.countActive(); }
    public double sumActiveRevenue() { return subDao.sumActiveRevenue(); }
}
