package model.role;

import javax.swing.JPanel;
import model.UserAccount;

/**
 * Admin of the contractor: assigns crews and plows to work orders, manages the fleet and operators, requests road salt.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class DispatcherRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.DISPATCHER;
    }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return new ui.contractor.ContractorWorkAreaJPanel(user);
    }
}
