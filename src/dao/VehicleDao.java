package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Vehicle;

/**
 * CRUD for the contractor's fleet.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class VehicleDao implements CrudDao<Vehicle> {

    @Override
    public int create(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicle (plate, vehicle_type, status, enterprise_id) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlate());
            ps.setString(2, v.getVehicleType());
            ps.setString(3, v.getStatus());
            ps.setInt(4, v.getEnterpriseId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                v.setId(keys.getInt(1));
                return v.getId();
            }
        }
    }

    @Override
    public void update(Vehicle v) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection()) {
            update(c, v);
        }
    }

    /**
     * Updates a vehicle inside an existing transaction.
     *
     * @param c the open connection
     * @param v the vehicle
     * @throws SQLException on a database error
     */
    public void update(Connection c, Vehicle v) throws SQLException {
        String sql = "UPDATE vehicle SET plate = ?, vehicle_type = ?, status = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getPlate());
            ps.setString(2, v.getVehicleType());
            ps.setString(3, v.getStatus());
            ps.setInt(4, v.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM vehicle WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Vehicle findById(int id) throws SQLException {
        List<Vehicle> list = query("SELECT * FROM vehicle WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Vehicle> findAll() throws SQLException {
        return query("SELECT * FROM vehicle ORDER BY plate");
    }

    /**
     * @param plate a plate number
     * @param excludeId an id to ignore (the vehicle being edited), or 0
     * @return true if another vehicle has this plate
     * @throws SQLException on a database error
     */
    public boolean plateExists(String plate, int excludeId) throws SQLException {
        return !query("SELECT * FROM vehicle WHERE plate = ? AND id <> ?", plate, excludeId).isEmpty();
    }

    private List<Vehicle> query(String sql, Object... params) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehicle v = new Vehicle();
                    v.setId(rs.getInt("id"));
                    v.setPlate(rs.getString("plate"));
                    v.setVehicleType(rs.getString("vehicle_type"));
                    v.setStatus(rs.getString("status"));
                    v.setEnterpriseId(rs.getInt("enterprise_id"));
                    list.add(v);
                }
            }
        }
        return list;
    }
}
