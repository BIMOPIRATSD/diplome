package com.example.diplom.dao;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.model.MaterialReceipt;
import com.example.diplom.model.ReceiptItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialReceiptDao {

    private static final String SELECT_BASE =
        "SELECT mr.*, " +
        "op.last_name||' '||op.first_name AS op_name, " +
        "cl.last_name||' '||cl.first_name AS cl_name, " +
        "rp.name AS rp_name " +
        "FROM material_receipts mr " +
        "JOIN users op ON mr.operator_id=op.id " +
        "LEFT JOIN users cl ON mr.client_id=cl.id " +
        "JOIN reception_points rp ON mr.reception_point_id=rp.id ";

    private MaterialReceipt map(ResultSet rs) throws SQLException {
        MaterialReceipt r = new MaterialReceipt();
        r.setId(rs.getInt("id"));
        r.setOperatorId(rs.getInt("operator_id"));
        r.setOperatorName(rs.getString("op_name"));
        r.setClientId(rs.getObject("client_id", Integer.class));
        r.setClientName(rs.getString("cl_name"));
        r.setReceptionPointId(rs.getInt("reception_point_id"));
        r.setReceptionPointName(rs.getString("rp_name"));
        r.setRequestId(rs.getObject("request_id", Integer.class));
        Timestamp ts = rs.getTimestamp("receipt_date");
        if (ts != null) r.setReceiptDate(ts.toLocalDateTime());
        r.setTotalAmount(rs.getDouble("total_amount"));
        r.setNotes(rs.getString("notes"));
        return r;
    }

    private List<ReceiptItem> findItems(int receiptId, Connection c) throws SQLException {
        List<ReceiptItem> items = new ArrayList<>();
        String sql = "SELECT ri.*, m.name AS mat_name FROM receipt_items ri " +
                     "JOIN materials m ON ri.material_id=m.id WHERE ri.receipt_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, receiptId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReceiptItem item = new ReceiptItem();
                item.setId(rs.getInt("id"));
                item.setReceiptId(receiptId);
                item.setMaterialId(rs.getInt("material_id"));
                item.setMaterialName(rs.getString("mat_name"));
                item.setWeight(rs.getDouble("weight"));
                item.setPricePerKg(rs.getDouble("price_per_kg"));
                item.setAmount(rs.getDouble("amount"));
                items.add(item);
            }
        }
        return items;
    }

    public List<MaterialReceipt> findAll() {
        List<MaterialReceipt> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY mr.receipt_date DESC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<MaterialReceipt> findByClient(int clientId) {
        List<MaterialReceipt> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE mr.client_id=? ORDER BY mr.receipt_date DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Optional<MaterialReceipt> findById(int id) {
        String sql = SELECT_BASE + "WHERE mr.id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                MaterialReceipt r = map(rs);
                r.setItems(findItems(id, c));
                return Optional.of(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    public MaterialReceipt save(MaterialReceipt receipt) {
        String sql = "INSERT INTO material_receipts(operator_id,client_id,reception_point_id," +
                     "request_id,total_amount,notes) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, receipt.getOperatorId());
                setNullableInt(ps, 2, receipt.getClientId());
                ps.setInt(3, receipt.getReceptionPointId());
                setNullableInt(ps, 4, receipt.getRequestId());
                ps.setDouble(5, receipt.getTotalAmount());
                ps.setString(6, receipt.getNotes());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) receipt.setId(rs.getInt(1));
            }
            String itemSql = "INSERT INTO receipt_items(receipt_id,material_id,weight,price_per_kg,amount) " +
                             "VALUES(?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(itemSql)) {
                for (ReceiptItem item : receipt.getItems()) {
                    ps.setInt(1, receipt.getId());
                    ps.setInt(2, item.getMaterialId());
                    ps.setDouble(3, item.getWeight());
                    ps.setDouble(4, item.getPricePerKg());
                    ps.setDouble(5, item.getAmount());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return receipt;
    }

    private void setNullableInt(PreparedStatement ps, int idx, Integer val) throws SQLException {
        if (val != null) ps.setInt(idx, val);
        else ps.setNull(idx, Types.INTEGER);
    }
}
