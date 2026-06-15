package com.example.diplom.dao;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.model.BatchStatus;
import com.example.diplom.model.RecyclingBatch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecyclingBatchDao {

    private static final String SELECT_BASE =
        "SELECT rb.*, " +
        "op.last_name||' '||op.first_name AS op_name, " +
        "m.name AS mat_name, " +
        "rp.name AS rp_name " +
        "FROM recycling_batches rb " +
        "JOIN users op ON rb.operator_id=op.id " +
        "JOIN materials m ON rb.material_id=m.id " +
        "JOIN reception_points rp ON rb.reception_point_id=rp.id ";

    private RecyclingBatch map(ResultSet rs) throws SQLException {
        RecyclingBatch b = new RecyclingBatch();
        b.setId(rs.getInt("id"));
        b.setOperatorId(rs.getInt("operator_id"));
        b.setOperatorName(rs.getString("op_name"));
        b.setMaterialId(rs.getInt("material_id"));
        b.setMaterialName(rs.getString("mat_name"));
        b.setReceptionPointId(rs.getInt("reception_point_id"));
        b.setReceptionPointName(rs.getString("rp_name"));
        b.setTotalWeight(rs.getDouble("total_weight"));
        b.setRecyclerName(rs.getString("recycler_name"));
        b.setRecyclerContract(rs.getString("recycler_contract"));
        b.setStatus(BatchStatus.fromString(rs.getString("status")));
        Date d = rs.getDate("sent_date");
        if (d != null) b.setSentDate(d.toLocalDate());
        b.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) b.setCreatedAt(ts.toLocalDateTime());
        return b;
    }

    public List<RecyclingBatch> findAll() {
        List<RecyclingBatch> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY rb.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Optional<RecyclingBatch> findById(int id) {
        String sql = SELECT_BASE + "WHERE rb.id=?";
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

    public RecyclingBatch save(RecyclingBatch b) {
        String sql = "INSERT INTO recycling_batches(operator_id,material_id,reception_point_id," +
                     "total_weight,recycler_name,recycler_contract,status,sent_date,notes) " +
                     "VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getOperatorId());
            ps.setInt(2, b.getMaterialId());
            ps.setInt(3, b.getReceptionPointId());
            ps.setDouble(4, b.getTotalWeight());
            ps.setString(5, b.getRecyclerName());
            ps.setString(6, b.getRecyclerContract());
            ps.setString(7, b.getStatus().name());
            ps.setObject(8, b.getSentDate());
            ps.setString(9, b.getNotes());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) b.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return b;
    }

    public void updateStatus(int id, BatchStatus status) {
        String sql = "UPDATE recycling_batches SET status=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM recycling_batches WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
