package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.UserAccount;
import model.role.RoleType;

/**
 * CRUD for user accounts.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class UserAccountDao implements CrudDao<UserAccount> {

    private static final String SELECT = "SELECT u.*, o.name AS org_name, w.name AS ward_name FROM user_account u"
            + " JOIN organization o ON o.id = u.organization_id LEFT JOIN ward w ON w.id = u.ward_id ";

    @Override
    public int create(UserAccount u) throws SQLException {
        String sql = "INSERT INTO user_account (username, password_hash, full_name, email, phone, role,"
                + " organization_id, ward_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            bindProfile(ps, u, 3);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                u.setId(keys.getInt(1));
                return u.getId();
            }
        }
    }

    @Override
    public void update(UserAccount u) throws SQLException {
        String sql = "UPDATE user_account SET username = ?, password_hash = ?, full_name = ?, email = ?, phone = ?,"
                + " role = ?, organization_id = ?, ward_id = ? WHERE id = ?";
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            bindProfile(ps, u, 3);
            ps.setInt(9, u.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Stores a new password hash for one account.
     *
     * @param id   the account id
     * @param hash the SHA-256 hash of the new password
     * @throws SQLException on a database error
     */
    public void updatePassword(int id, String hash) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE user_account SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private void bindProfile(PreparedStatement ps, UserAccount u, int i) throws SQLException {
        ps.setString(i, u.getFullName());
        ps.setString(i + 1, u.getEmail());
        ps.setString(i + 2, u.getPhone());
        ps.setString(i + 3, u.getRoleType().name());
        ps.setInt(i + 4, u.getOrganizationId());
        if (u.getWardId() == null) {
            ps.setNull(i + 5, Types.INTEGER);
        } else {
            ps.setInt(i + 5, u.getWardId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM user_account WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public UserAccount findById(int id) throws SQLException {
        List<UserAccount> list = query(SELECT + "WHERE u.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<UserAccount> findAll() throws SQLException {
        return query(SELECT + "ORDER BY u.id");
    }

    /**
     * @param username the username
     * @return the account, or null
     * @throws SQLException on a database error
     */
    public UserAccount findByUsername(String username) throws SQLException {
        List<UserAccount> list = query(SELECT + "WHERE u.username = ?", username);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * @param role the role
     * @return every account with that role
     * @throws SQLException on a database error
     */
    public List<UserAccount> findByRole(RoleType role) throws SQLException {
        return query(SELECT + "WHERE u.role = ? ORDER BY u.full_name", role.name());
    }

    /**
     * @param username the username to check
     * @param email    the email to check
     * @param excludeId an id to ignore (the account being edited), or 0
     * @return an error message if the username or email is taken, else null
     * @throws SQLException on a database error
     */
    public String findDuplicate(String username, String email, int excludeId) throws SQLException {
        String sql = "SELECT username, email FROM user_account WHERE (username = ? OR email = ?) AND id <> ?";
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1).equals(username)
                            ? "The username \"" + username + "\" is already taken."
                            : "The email " + email + " is already registered.";
                }
            }
        }
        return null;
    }

    /**
     * @param userId the user
     * @return how many work requests the user sent or handled
     * @throws SQLException on a database error
     */
    public int countRequests(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM work_request WHERE sender_id = ? OR receiver_id = ?";
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private List<UserAccount> query(String sql, Object... params) throws SQLException {
        List<UserAccount> list = new ArrayList<>();
        try (Connection c = DatabaseConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UserAccount u = new UserAccount();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setFullName(rs.getString("full_name"));
                    u.setEmail(rs.getString("email"));
                    u.setPhone(rs.getString("phone"));
                    u.setRoleType(RoleType.valueOf(rs.getString("role")));
                    u.setOrganizationId(rs.getInt("organization_id"));
                    int ward = rs.getInt("ward_id");
                    u.setWardId(rs.wasNull() ? null : ward);
                    u.setOrganizationName(rs.getString("org_name"));
                    u.setWardName(rs.getString("ward_name"));
                    list.add(u);
                }
            }
        }
        return list;
    }
}
