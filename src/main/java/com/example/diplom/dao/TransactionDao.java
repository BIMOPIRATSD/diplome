package com.example.diplom.dao;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    private Transaction map(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setUserName(rs.getString("user_name"));
        t.setReceiptId(rs.getObject("receipt_id", Integer.class));
        t.setAmount(rs.getDouble("amount"));
        t.setEcoPoints(rs.getInt("eco_points"));
        t.setType(rs.getString("type"));
        t.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        return t;
    }

    public List<Transaction> findByUser(int userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, u.last_name||' '||u.first_name AS user_name " +
                     "FROM transactions t JOIN users u ON t.user_id=u.id " +
                     "WHERE t.user_id=? ORDER BY t.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, u.last_name||' '||u.first_name AS user_name " +
                     "FROM transactions t JOIN users u ON t.user_id=u.id " +
                     "ORDER BY t.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Transaction save(Transaction t) {
        String sql = "INSERT INTO transactions(user_id,receipt_id,amount,eco_points,type,description) " +
                     "VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getUserId());
            if (t.getReceiptId() != null) ps.setInt(2, t.getReceiptId());
            else ps.setNull(2, Types.INTEGER);
            ps.setDouble(3, t.getAmount());
            ps.setInt(4, t.getEcoPoints());
            ps.setString(5, t.getType());
            ps.setString(6, t.getDescription());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) t.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return t;
    }
}
