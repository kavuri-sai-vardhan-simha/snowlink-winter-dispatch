package model.role;

import javax.swing.JPanel;
import model.UserAccount;

/**
 * Admin of the City Works Department: triages reports, issues work orders, verifies work, approves salt and manages residents.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class CitySupervisorRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.CITY_SUPERVISOR;
    }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return new ui.city.CityWorkAreaJPanel(user);
    }
}
