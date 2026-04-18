package tn.gymrat.dao;

import tn.gymrat.exception.DataAccessException;
import tn.gymrat.model.Client;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {

    public boolean clientCodeExists(String code) {
        String sql = "SELECT 1 FROM clients WHERE client_code = ? LIMIT 1";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            throw new DataAccessException("Erreur vérification code client", e);
        }
    }

    public void insert(Client client) {
        String sql = "INSERT INTO clients(client_code, first_name, last_name, phone, email) VALUES(?,?,?,?,?)";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getClientCode());
            ps.setString(2, client.getFirstName());
            ps.setString(3, client.getLastName());
            ps.setString(4, client.getPhone());
            ps.setString(5, client.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) client.setId(keys.getInt(1));
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new DataAccessException("Code client déjà utilisé, réessayez.", dup);
        } catch (Exception e) {
            throw new DataAccessException("Insertion client impossible", e);
        }
    }

    public void update(Client client) {
        String sql = "UPDATE clients SET first_name=?, last_name=?, phone=?, email=? WHERE id=?";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, client.getFirstName());
            ps.setString(2, client.getLastName());
            ps.setString(3, client.getPhone());
            ps.setString(4, client.getEmail());
            ps.setInt(5, client.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new DataAccessException("Modification client impossible", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM clients WHERE id=?";
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new DataAccessException("Suppression client impossible", e);
        }
    }

    public List<Client> findAll() {
        String sql = "SELECT id, client_code, first_name, last_name, phone, email, created_at FROM clients ORDER BY id DESC";
        List<Client> list = new ArrayList<>();
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
                list.add(new Client(
                        rs.getInt("id"),
                        rs.getString("client_code"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        createdAt
                ));
            }
            return list;
        } catch (Exception e) {
            throw new DataAccessException("Lecture clients impossible", e);
        }
    }
}
