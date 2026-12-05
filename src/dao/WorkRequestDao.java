package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.workrequest.CrewAssignmentRequest;
import model.workrequest.FieldRequest;
import model.workrequest.RequestStatus;
import model.workrequest.RequestType;
import model.workrequest.SaltRestockRequest;
import model.workrequest.WorkRequest;

/**
 * CRUD for all four kinds of work request. They share one table
 * (single-table inheritance): request_type says which subclass a row is.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class WorkRequestDao implements CrudDao<WorkRequest> {

    private static final String SELECT = "SELECT r.*, s.full_name AS sender_name, h.full_name AS receiver_name,"
            + " w.name AS ward_name, v.plate AS vehicle_plate FROM work_request r"
            + " JOIN user_account s ON s.id = r.sender_id"
            + " LEFT JOIN user_account h ON h.id = r.receiver_id"
            + " LEFT JOIN ward w ON w.id = r.ward_id"
            + " LEFT JOIN vehicle v ON v.id = r.vehicle_id ";

    private static final String COLUMNS = "request_type, status, sender_id, receiver_id, receiver_org_id, parent_id,"
            + " ward_id, address, issue_type, priority, vehicle_id, quantity_tonnes, needed_by, message,"
            + " response_note, resolved_at";

    @Override
    public int create(WorkRequest r) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection()) {
            return create(c, r);
        }
    }

    /**
     * Inserts a request inside an existing transaction.
     *
     * @param c the open connection
     * @param r the request
     * @return the generated id
     * @throws SQLException on a database error
     */
    public int create(Connection c, WorkRequest r) throws SQLException {
        String sql = "INSERT INTO work_request (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, r);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                r.setId(keys.getInt(1));
                return r.getId();
            }
        }
    }

    @Override
    public void update(WorkRequest r) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection()) {
            update(c, r);
        }
    }

    /**
     * Updates a request inside an existing transaction.
     *
     * @param c the open connection
     * @param r the request
     * @throws SQLException on a database error
     */
    public void update(Connection c, WorkRequest r) throws SQLException {
        String sql = "UPDATE work_request SET " + COLUMNS.replace(",", " = ?,") + " = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, r);
            ps.setInt(17, r.getId());
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, WorkRequest r) throws SQLException {
        ps.setString(1, r.getType().name());
        ps.setString(2, r.getStatus().name());
        ps.setInt(3, r.getSenderId());
        setInt(ps, 4, r.getReceiverId());
        ps.setInt(5, r.getReceiverOrgId());
        setInt(ps, 6, r.getParentId());
        Integer ward = null;
        String address = null;
        String issue = null;
        String priority = null;
        Integer vehicle = null;
        Integer tonnes = null;
        Date neededBy = null;
        if (r instanceof FieldRequest f) {
            ward = f.getWardId();
            address = f.getAddress();
            issue = f.getIssueType();
            priority = f.getPriority();
        }
        if (r instanceof CrewAssignmentRequest a) {
            vehicle = a.getVehicleId();
        }
        if (r instanceof SaltRestockRequest s) {
            address = s.getDepot();
            tonnes = s.getQuantityTonnes();
            neededBy = s.getNeededBy() == null ? null : Date.valueOf(s.getNeededBy());
        }
        setInt(ps, 7, ward);
        ps.setString(8, address);
        ps.setString(9, issue);
        ps.setString(10, priority);
        setInt(ps, 11, vehicle);
        setInt(ps, 12, tonnes);
        ps.setDate(13, neededBy);
        ps.setString(14, r.getMessage());
        ps.setString(15, r.getResponseNote());
        ps.setTimestamp(16, r.getResolvedAt() == null ? null : Timestamp.valueOf(r.getResolvedAt()));
    }

    private static void setInt(PreparedStatement ps, int i, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(i, Types.INTEGER);
        } else {
            ps.setInt(i, value);
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM work_request WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public WorkRequest findById(int id) throws SQLException {
        List<WorkRequest> list = query(SELECT + "WHERE r.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<WorkRequest> findAll() throws SQLException {
        return query(SELECT + "ORDER BY r.id DESC");
    }

    /**
     * @param type the request type
     * @return every request of that type, newest first
     * @throws SQLException on a database error
     */
    public List<WorkRequest> findByType(RequestType type) throws SQLException {
        return query(SELECT + "WHERE r.request_type = ? ORDER BY r.id DESC", type.name());
    }

    /**
     * @param type     the request type
     * @param senderId the sender
     * @return requests of that type sent by that user, newest first
     * @throws SQLException on a database error
     */
    public List<WorkRequest> findBySender(RequestType type, int senderId) throws SQLException {
        return query(SELECT + "WHERE r.request_type = ? AND r.sender_id = ? ORDER BY r.id DESC", type.name(), senderId);
    }

    /**
     * @param type       the request type
     * @param receiverId the receiving user
     * @return requests of that type addressed to that user, newest first
     * @throws SQLException on a database error
     */
    public List<WorkRequest> findByReceiver(RequestType type, int receiverId) throws SQLException {
        return query(SELECT + "WHERE r.request_type = ? AND r.receiver_id = ? ORDER BY r.id DESC",
                type.name(), receiverId);
    }

    /**
     * @param type     the request type
     * @param parentId the request that created them
     * @return the child requests
     * @throws SQLException on a database error
     */
    public List<WorkRequest> findByParent(RequestType type, int parentId) throws SQLException {
        return query(SELECT + "WHERE r.request_type = ? AND r.parent_id = ? ORDER BY r.id", type.name(), parentId);
    }

    /**
     * Counts requests of one type grouped by a column, for the dashboard.
     *
     * @param type   the request type
     * @param column one of "ward", "status", "issue", "priority"
     * @return label to count, in display order
     * @throws SQLException on a database error
     */
    public Map<String, Integer> countBy(RequestType type, String column) throws SQLException {
        String group = switch (column) {
            case "ward" -> "CONCAT(LPAD(w.id, 2, '0'), ' ', w.name)";
            case "status" -> "r.status";
            case "issue" -> "r.issue_type";
            case "priority" -> "r.priority";
            default -> throw new IllegalArgumentException(column);
        };
        String sql = "SELECT " + group + " AS label, COUNT(*) AS n FROM work_request r LEFT JOIN ward w ON w.id = r.ward_id"
                + " WHERE r.request_type = ? GROUP BY label ORDER BY n DESC, label";
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("label"), rs.getInt("n"));
                }
            }
        }
        return map;
    }

    private List<WorkRequest> query(String sql, Object... params) throws SQLException {
        List<WorkRequest> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    private WorkRequest map(ResultSet rs) throws SQLException {
        WorkRequest r = RequestType.valueOf(rs.getString("request_type")).newRequest();
        r.setId(rs.getInt("id"));
        r.setStatus(RequestStatus.valueOf(rs.getString("status")));
        r.setSenderId(rs.getInt("sender_id"));
        int receiver = rs.getInt("receiver_id");
        r.setReceiverId(rs.wasNull() ? null : receiver);
        r.setReceiverOrgId(rs.getInt("receiver_org_id"));
        int parent = rs.getInt("parent_id");
        r.setParentId(rs.wasNull() ? null : parent);
        r.setMessage(rs.getString("message"));
        r.setResponseNote(rs.getString("response_note"));
        Timestamp created = rs.getTimestamp("created_at");
        r.setCreatedAt(created == null ? null : created.toLocalDateTime());
        Timestamp resolved = rs.getTimestamp("resolved_at");
        r.setResolvedAt(resolved == null ? null : resolved.toLocalDateTime());
        r.setSenderName(rs.getString("sender_name"));
        r.setReceiverName(rs.getString("receiver_name"));
        if (r instanceof FieldRequest f) {
            f.setWardId(rs.getInt("ward_id"));
            f.setWardName(rs.getString("ward_name"));
            f.setAddress(rs.getString("address"));
            f.setIssueType(rs.getString("issue_type"));
            f.setPriority(rs.getString("priority"));
        }
        if (r instanceof CrewAssignmentRequest a) {
            int vehicle = rs.getInt("vehicle_id");
            a.setVehicleId(rs.wasNull() ? null : vehicle);
            a.setVehiclePlate(rs.getString("vehicle_plate"));
        }
        if (r instanceof SaltRestockRequest s) {
            s.setDepot(rs.getString("address"));
            s.setQuantityTonnes(rs.getInt("quantity_tonnes"));
            Date needed = rs.getDate("needed_by");
            s.setNeededBy(needed == null ? null : needed.toLocalDate());
        }
        return r;
    }
}
