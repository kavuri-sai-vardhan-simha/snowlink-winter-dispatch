package model.role;

import javax.swing.JPanel;
import model.UserAccount;

/**
 * A role decides what a signed-in user can do. Each subclass builds its
 * own work area, so the main window never needs to know which role is
 * signed in (polymorphism).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public abstract class Role {

    /** @return which role this is */
    public abstract RoleType getType();

    /**
     * Builds the screen this role works in.
     *
     * @param user the signed-in user
     * @return the work area panel
     */
    public abstract JPanel createWorkArea(UserAccount user);

    /** @return true for administrator roles */
    public boolean isAdmin() {
        return getType().isAdmin();
    }

    @Override
    public String toString() {
        return getType().getLabel();
    }
}
