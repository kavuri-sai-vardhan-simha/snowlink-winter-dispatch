package model.role;

import javax.swing.JPanel;
import model.UserAccount;

/**
 * Reports winter hazards (icy sidewalks, unplowed streets) and follows their progress.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class ResidentRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.RESIDENT;
    }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return new ui.resident.ResidentWorkAreaJPanel(user);
    }
}
