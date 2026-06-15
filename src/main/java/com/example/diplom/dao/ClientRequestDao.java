package com.example.diplom.dao;

import com.example.diplom.config.DatabaseConfig;
import com.example.diplom.model.ClientRequest;
import com.example.diplom.model.RequestItem;
import com.example.diplom.model.RequestStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRequestDao {

    private static final String SELECT_BASE =
        "SELECT cr.*, " +
        "u.last_name||' '||u.first_name AS client_name, " +
        "rp.name AS rp_name, " +
        "d.last_name||' '||d.first_name AS driver_name " +
        "FROM client_requests cr " +
        "JOIN users u ON cr.client_id = u.id " +
        "LEFT JOIN reception_points rp ON cr.reception_point_id = rp.id " +
        "LEFT JOIN users d ON cr.driver_id = d.id ";

    private ClientRequest map(ResultSet rs) throws SQLException {
        ClientRequest r = new ClientRequest();
        r.setId(rs.getInt("id"));
        r.setClientId(rs.getInt("client_id"));
        r.setClientName(rs.getString("client_name"));
        r.setReceptionPointId(rs.getObject("reception_point_id", Integer.class));
        r.setReceptionPointName(rs.getString("rp_name"));
        r.setDriverId(rs.getObject("driver_id", Integer.class));
        r.setDriverName(rs.getString("driver_name"));
        r.setStatus(RequestStatus.fromString(rs.getString("status")));
        r.setPickupAddress(rs.getString("pickup_address"));
        Date d = rs.getDate("scheduled_date");
        if (d != null) r.setScheduledDate(d.toLocalDate());
        r.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    }

    public List<ClientRequest> findAll() {
        List<ClientRequest> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY cr.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ClientRequest> findByClient(int clientId) {
        List<ClientRequest> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE cr.client_id=? ORDER BY cr.created_at DESC";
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

    public List<ClientRequest> findByDriver(int driverId) {
        List<ClientRequest> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE cr.driver_id=? ORDER BY cr.scheduled_date";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ClientRequest> findPending() {
        List<ClientRequest> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE cr.status='PENDING' ORDER BY cr.created_at";
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Optional<ClientRequest> findById(int id) {
        String sql = SELECT_BASE + "WHERE cr.id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ClientRequest req = map(rs);
                req.setItems(findItems(id, c));
                return Optional.of(req);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    private List<RequestItem> findItems(int requestId, Connection c) throws SQLException {
        List<RequestItem> items = new ArrayList<>();
        String sql = "SELECT ri.*, m.name AS mat_name FROM request_items ri " +
                     "JOIN materials m ON ri.material_id=m.id WHERE ri.request_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RequestItem item = new RequestItem();
                item.setId(rs.getInt("id"));
                item.setRequestId(requestId);
                item.setMaterialId(rs.getInt("material_id"));
                item.setMaterialName(rs.getString("mat_name"));
                double ew = rs.getDouble("estimated_weight");
                item.setEstimatedWeight(rs.wasNull() ? null : ew);
                double aw = rs.getDouble("actual_weight");
                item.setActualWeight(rs.wasNull() ? null : aw);
                items.add(item);
            }
        }
        return items;
    }

    public ClientRequest save(ClientRequest req) {
        String sql = "INSERT INTO client_requests(client_id,reception_point_id,driver_id,status," +
                     "pickup_address,scheduled_date,notes) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, req.getClientId());
                setNullableInt(ps, 2, req.getReceptionPointId());
                setNullableInt(ps, 3, req.getDriverId());
                ps.setString(4, req.getStatus().name());
                ps.setString(5, req.getPickupAddress());
                ps.setObject(6, req.getScheduledDate());
                ps.setString(7, req.getNotes());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) req.setId(rs.getInt(1));
            }
            saveItems(req.getId(), req.getItems(), c);
            c.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return req;
    }

    public void updateStatus(int requestId, RequestStatus status, Integer driverId) {
        String sql = "UPDATE client_requests SET status=?, driver_id=?, updated_at=NOW() WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            setNullableInt(ps, 2, driverId);
            ps.setInt(3, requestId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM client_requests WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveItems(int requestId, List<RequestItem> items, Connection c) throws SQLException {
        String sql = "INSERT INTO request_items(request_id,material_id,estimated_weight) VALUES(?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (RequestItem item : items) {
                ps.setInt(1, requestId);
                ps.setInt(2, item.getMaterialId());
                if (item.getEstimatedWeight() != null) ps.setDouble(3, item.getEstimatedWeight());
                else ps.setNull(3, Types.NUMERIC);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void setNullableInt(PreparedStatement ps, int idx, Integer val) throws SQLException {
        if (val != null) ps.setInt(idx, val);
        else ps.setNull(idx, Types.INTEGER);
    }
}
