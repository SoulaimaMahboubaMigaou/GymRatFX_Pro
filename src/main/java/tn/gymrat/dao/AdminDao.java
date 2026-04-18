package tn.gymrat.dao;

import tn.gymrat.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDao {

    public String getCodeHash() {
        String sql = "SELECT code_hash FROM admin ORDER BY id LIMIT 1";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (Exception e) {
            throw new DataAccessException("Impossible de lire le code admin", e);
        }
    }

    public void updateCodeHash(String newHash) {
        String sql = "UPDATE admin SET code_hash=? WHERE id=(SELECT id FROM (SELECT id FROM admin ORDER BY id LIMIT 1) a)";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new DataAccessException("Impossible de changer le code admin", e);
        }
    }
}
