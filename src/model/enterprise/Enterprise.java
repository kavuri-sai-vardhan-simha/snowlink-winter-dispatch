package model.enterprise;

import java.util.List;
import model.role.RoleType;

/**
 * An organisation that takes part in the snow-clearing ecosystem.
 * Each concrete enterprise states its mission and the roles it employs.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public abstract class Enterprise {

    private int id;
    private String name;

    protected Enterprise(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @return the kind of enterprise */
    public abstract EnterpriseType getType();

    /** @return one sentence on why this enterprise is needed */
    public abstract String getMission();

    /** @return the roles that work inside this enterprise */
    public abstract List<RoleType> getSupportedRoles();

    /**
     * Creates the right subclass for a type read from the database.
     *
     * @param id   enterprise id
     * @param name enterprise name
     * @param type enterprise type
     * @return a CityWorksEnterprise or ContractorEnterprise
     */
    public static Enterprise of(int id, String name, EnterpriseType type) {
        return switch (type) {
            case CITY_WORKS -> new CityWorksEnterprise(id, name);
            case CONTRACTOR -> new ContractorEnterprise(id, name);
        };
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
