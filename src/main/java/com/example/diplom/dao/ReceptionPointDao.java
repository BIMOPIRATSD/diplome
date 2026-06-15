package com.example.diplom.dao;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.model.ReceptionPoint;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReceptionPointDao {

    private ReceptionPoint map(ResultSet rs) throws SQLException {
        ReceptionPoint p = new ReceptionPoint();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setAddress(rs.getString("address"));
        p.setPhone(rs.getString("phone"));
        p.setWorkingHours(rs.getString("working_hours"));
        p.setActive(rs.getBoolean("is_active"));
        return p;
    }

    public List<ReceptionPoint> findAll() {
        List<ReceptionPoint> list = new ArrayList<>();
        String sql = "SELECT * FROM reception_points ORDER BY name";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ReceptionPoint> findActive() {
        List<ReceptionPoint> list = new ArrayList<>();
        String sql = "SELECT * FROM reception_points WHERE is_active=TRUE ORDER BY name";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Optional<ReceptionPoint> findById(int id) {
        String sql = "SELECT * FROM reception_points WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    public ReceptionPoint save(ReceptionPoint p) {
        String sql = "INSERT INTO reception_points(name,address,phone,working_hours,is_active) " +
                     "VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getAddress());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getWorkingHours());
            ps.setBoolean(5, p.isActive());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) p.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return p;
    }

    public void update(ReceptionPoint p) {
        String sql = "UPDATE reception_points SET name=?,address=?,phone=?,working_hours=?,is_active=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getAddress());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getWorkingHours());
            ps.setBoolean(5, p.isActive());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "UPDATE reception_points SET is_active=FALSE WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
