package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Ward;

/**
 * Reads the city's wards.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class WardDao implements ReadDao<Ward> {

    @Override
    public Ward findById(int id) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT id, name FROM ward WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Ward(rs.getInt(1), rs.getString(2)) : null;
            }
        }
    }

    @Override
    public List<Ward> findAll() throws SQLException {
        List<Ward> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT id, name FROM ward ORDER BY id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Ward(rs.getInt(1), rs.getString(2)));
            }
        }
        return list;
    }
}
