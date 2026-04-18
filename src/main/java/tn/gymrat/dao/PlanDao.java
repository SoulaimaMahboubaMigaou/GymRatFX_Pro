package tn.gymrat.dao;

import tn.gymrat.exception.DataAccessException;
import tn.gymrat.model.Plan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlanDao {

    public List<Plan> findAll() {
        String sql = "SELECT id, name, duration_months, price FROM plans ORDER BY duration_months";
        List<Plan> list = new ArrayList<>();
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Plan(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("duration_months"),
                        rs.getDouble("price")
                ));
            }
            return list;
        } catch (Exception e) {
            throw new DataAccessException("Lecture plans impossible", e);
        }
    }
}
