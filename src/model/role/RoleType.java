package model.role;

import model.enterprise.EnterpriseType;

/**
 * The four roles in SnowLink: two normal users and two administrators,
 * spread across the two enterprises.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public enum RoleType {
    RESIDENT("Resident", false, EnterpriseType.CITY_WORKS),
    CITY_SUPERVISOR("City Supervisor", true, EnterpriseType.CITY_WORKS),
    DISPATCHER("Contractor Dispatcher", true, EnterpriseType.CONTRACTOR),
    PLOW_OPERATOR("Plow Operator", false, EnterpriseType.CONTRACTOR);

    private final String label;
    private final boolean admin;
    private final EnterpriseType enterpriseType;

    RoleType(String label, boolean admin, EnterpriseType enterpriseType) {
        this.label = label;
        this.admin = admin;
        this.enterpriseType = enterpriseType;
    }

    public String getLabel() {
        return label;
    }

    /** @return true for the two admin roles */
    public boolean isAdmin() {
        return admin;
    }

    /** @return the enterprise this role belongs to */
    public EnterpriseType getEnterpriseType() {
        return enterpriseType;
    }

    /** @return a new Role object of the matching subclass */
    public Role createRole() {
        return switch (this) {
            case RESIDENT -> new ResidentRole();
            case CITY_SUPERVISOR -> new CitySupervisorRole();
            case DISPATCHER -> new DispatcherRole();
            case PLOW_OPERATOR -> new PlowOperatorRole();
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
