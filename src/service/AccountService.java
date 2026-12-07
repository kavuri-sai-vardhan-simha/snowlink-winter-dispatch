package service;

import dao.EnterpriseDao;
import dao.UserAccountDao;
import java.sql.SQLException;
import java.util.List;
import model.UserAccount;
import model.enterprise.Organizations;
import model.role.RoleType;
import util.PasswordUtil;
import util.Validator;

/**
 * Signing in and the admin screens that manage accounts (residents for
 * the city supervisor, plow operators for the dispatcher).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class AccountService {

    private final UserAccountDao userDao = new UserAccountDao();
    private final EnterpriseDao enterpriseDao = new EnterpriseDao();

    /**
     * Checks a username and password.
     *
     * @param username the username
     * @param password the plain-text password
     * @return the account, or null if the details are wrong
     * @throws SQLException on a database error
     */
    public UserAccount authenticate(String username, String password) throws SQLException {
        UserAccount u = userDao.findByUsername(username.trim().toLowerCase());
        if (u != null && u.getPasswordHash().equals(PasswordUtil.hash(password))) {
            return u;
        }
        return null;
    }

    /**
     * @param role the role to list
     * @return all accounts with that role
     * @throws SQLException on a database error
     */
    public List<UserAccount> list(RoleType role) throws SQLException {
        return userDao.findByRole(role);
    }

    /**
     * Validates and saves an account. A new account needs a password;
     * when editing, an empty password keeps the old one.
     *
     * @param u        the account (id 0 for a new one)
     * @param password the new password, or empty to keep the current one
     * @return an error message, or null if saved
     * @throws SQLException on a database error
     */
    public String save(UserAccount u, String password) throws SQLException {
        boolean isNew = u.getId() == 0;
        String error = Validator.first(
                Validator.username(u.getUsername()),
                Validator.fullName(u.getFullName()),
                Validator.email(u.getEmail()),
                Validator.phone(u.getPhone()),
                isNew || !password.isEmpty() ? Validator.password(password) : null,
                u.getRoleType() == RoleType.RESIDENT && u.getWardId() == null ? "Please select the resident's ward." : null);
        if (error == null) {
            error = userDao.findDuplicate(u.getUsername(), u.getEmail(), u.getId());
        }
        if (error != null) {
            return error;
        }
        String org = u.getRoleType() == RoleType.RESIDENT ? Organizations.RESIDENT_SERVICES : Organizations.FIELD_CREWS;
        u.setOrganizationId(enterpriseDao.findOrganization(org).getId());
        if (!password.isEmpty()) {
            u.setPasswordHash(PasswordUtil.hash(password));
        }
        if (isNew) {
            userDao.create(u);
        } else {
            userDao.update(u);
        }
        return null;
    }

    /**
     * Changes the signed-in user's own password.
     *
     * @param u        the signed-in user
     * @param current  the current password
     * @param password the new password
     * @param confirm  the new password typed again
     * @return an error message, or null if changed
     * @throws SQLException on a database error
     */
    public String changePassword(UserAccount u, String current, String password, String confirm) throws SQLException {
        if (current.isEmpty()) {
            return "Enter your current password.";
        }
        if (!PasswordUtil.hash(current).equals(u.getPasswordHash())) {
            return "Your current password is not correct.";
        }
        String error = Validator.password(password);
        if (error != null) {
            return "New password: " + error;
        }
        if (!password.equals(confirm)) {
            return "The new passwords do not match.";
        }
        if (password.equals(current)) {
            return "The new password must be different from the current one.";
        }
        String hash = PasswordUtil.hash(password);
        userDao.updatePassword(u.getId(), hash);
        u.setPasswordHash(hash);
        return null;
    }

    /**
     * Deletes an account that has no work-request history.
     *
     * @param u the account
     * @return an error message, or null if deleted
     * @throws SQLException on a database error
     */
    public String delete(UserAccount u) throws SQLException {
        int n = userDao.countRequests(u.getId());
        if (n > 0) {
            return u.getFullName() + " has " + n + " work request(s) on record, so the account cannot be deleted"
                    + " (the history must be kept).";
        }
        userDao.delete(u.getId());
        return null;
    }
}
