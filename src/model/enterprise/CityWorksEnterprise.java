package model.enterprise;

import java.util.List;
import model.role.RoleType;

/**
 * The city's public works department. It owns the relationship with
 * residents, decides which reports become work orders, verifies the
 * finished work and controls the city's road-salt stock.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class CityWorksEnterprise extends Enterprise {

    public CityWorksEnterprise(int id, String name) {
        super(id, name);
    }

    @Override
    public EnterpriseType getType() {
        return EnterpriseType.CITY_WORKS;
    }

    @Override
    public String getMission() {
        return "Collects winter hazard reports from residents, prioritises them and pays for the clearing.";
    }

    @Override
    public List<RoleType> getSupportedRoles() {
        return List.of(RoleType.RESIDENT, RoleType.CITY_SUPERVISOR);
    }
}
