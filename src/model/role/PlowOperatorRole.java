package model.role;

import javax.swing.JPanel;
import model.UserAccount;

/**
 * Drives the plow: starts and completes assigned jobs with a completion note.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class PlowOperatorRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.PLOW_OPERATOR;
    }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return new ui.operator.OperatorWorkAreaJPanel(user);
    }
}
