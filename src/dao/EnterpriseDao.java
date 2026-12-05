package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.enterprise.Enterprise;
import model.enterprise.EnterpriseType;
import model.enterprise.Organization;

/**
 * Reads enterprises and their organizations.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class EnterpriseDao implements ReadDao<Enterprise> {

    @Override
    public Enterprise findById(int id) throws SQLException {
        for (Enterprise e : findAll()) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    @Override
    public List<Enterprise> findAll() throws SQLException {
        List<Enterprise> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT id, name, type FROM enterprise ORDER BY id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(Enterprise.of(rs.getInt(1), rs.getString(2), EnterpriseType.valueOf(rs.getString(3))));
            }
        }
        return list;
    }

    /**
     * @param type the enterprise type
     * @return the first enterprise of that type
     * @throws SQLException on a database error
     */
    public Enterprise findByType(EnterpriseType type) throws SQLException {
        for (Enterprise e : findAll()) {
            if (e.getType() == type) {
                return e;
            }
        }
        throw new SQLException("No enterprise of type " + type);
    }

    /**
     * @param enterpriseId the enterprise
     * @return its organizations
     * @throws SQLException on a database error
     */
    public List<Organization> findOrganizations(int enterpriseId) throws SQLException {
        List<Organization> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, enterprise_id, name FROM organization WHERE enterprise_id = ? ORDER BY id")) {
            ps.setInt(1, enterpriseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Organization(rs.getInt(1), rs.getInt(2), rs.getString(3)));
                }
            }
        }
        return list;
    }

    /**
     * @param name organization name
     * @return the organization
     * @throws SQLException if it does not exist
     */
    public Organization findOrganization(String name) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, enterprise_id, name FROM organization WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Organization(rs.getInt(1), rs.getInt(2), rs.getString(3));
                }
            }
        }
        throw new SQLException("Organization not found: " + name);
    }

    /**
     * @param organizationId the organization
     * @return the enterprise that owns it
     * @throws SQLException on a database error
     */
    public Enterprise findByOrganization(int organizationId) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT e.id, e.name, e.type FROM enterprise e JOIN organization o ON o.enterprise_id = e.id"
                        + " WHERE o.id = ?")) {
            ps.setInt(1, organizationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Enterprise.of(rs.getInt(1), rs.getString(2), EnterpriseType.valueOf(rs.getString(3)));
                }
            }
        }
        throw new SQLException("No enterprise for organization " + organizationId);
    }
}
