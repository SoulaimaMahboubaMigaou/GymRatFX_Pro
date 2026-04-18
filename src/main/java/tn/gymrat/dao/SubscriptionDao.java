package tn.gymrat.dao;

import tn.gymrat.exception.DataAccessException;
import tn.gymrat.model.Client;
import tn.gymrat.model.Plan;
import tn.gymrat.model.Subscription;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SubscriptionDao {

    public void insert(Subscription s) {
        String sql = "INSERT INTO subscriptions(client_id, plan_id, start_date, end_date, active) VALUES(?,?,?,?,?)";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getClient().getId());
            ps.setInt(2, s.getPlan().getId());
            ps.setDate(3, Date.valueOf(s.getStartDate()));
            ps.setDate(4, Date.valueOf(s.getEndDate()));
            ps.setBoolean(5, s.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getInt(1));
            }
        } catch (Exception e) {
            throw new DataAccessException("Insertion abonnement impossible", e);
        }
    }

    public List<Subscription> findAllWithJoins() {
        String sql = "SELECT s.id as sid, s.start_date, s.end_date, s.active, c.id as cid, c.client_code, c.first_name, c.last_name, c.phone, c.email, c.created_at, p.id as pid, p.name, p.duration_months, p.price FROM subscriptions s JOIN clients c ON c.id = s.client_id JOIN plans p ON p.id = s.plan_id ORDER BY s.id DESC";
        List<Subscription> list = new ArrayList<>();
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client client = new Client(
                        rs.getInt("cid"),
                        rs.getString("client_code"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null
                );
                Plan plan = new Plan(
                        rs.getInt("pid"),
                        rs.getString("name"),
                        rs.getInt("duration_months"),
                        rs.getDouble("price")
                );
                Subscription s = new Subscription(
                        rs.getInt("sid"),
                        client,
                        plan,
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getBoolean("active")
                );
                list.add(s);
            }
            return list;
        } catch (Exception e) {
            throw new DataAccessException("Lecture abonnements impossible", e);
        }
    }

    public void setActive(int subscriptionId, boolean active) {
        String sql = "UPDATE subscriptions SET active=? WHERE id=?";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, subscriptionId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new DataAccessException("Update active impossible", e);
        }
    }

    public int countActive() {
        String sql = "SELECT COUNT(*) FROM subscriptions WHERE active=TRUE";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (Exception e) {
            throw new DataAccessException("Count active impossible", e);
        }
    }

    public double sumActiveRevenue() {
        String sql = "SELECT COALESCE(SUM(p.price),0) FROM subscriptions s JOIN plans p ON p.id=s.plan_id WHERE s.active=TRUE";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        } catch (Exception e) {
            throw new DataAccessException("Somme revenue impossible", e);
        }
    }
}
