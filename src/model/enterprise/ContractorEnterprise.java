package model.enterprise;

import java.util.List;
import model.role.RoleType;

/**
 * The private snow-removal contractor. It owns the plows and the crews,
 * turns city work orders into crew assignments and asks the city for
 * road salt when its depots run low.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class ContractorEnterprise extends Enterprise {

    public ContractorEnterprise(int id, String name) {
        super(id, name);
    }

    @Override
    public EnterpriseType getType() {
        return EnterpriseType.CONTRACTOR;
    }

    @Override
    public String getMission() {
        return "Supplies the plows, salters and operators that physically clear streets and sidewalks.";
    }

    @Override
    public List<RoleType> getSupportedRoles() {
        return List.of(RoleType.DISPATCHER, RoleType.PLOW_OPERATOR);
    }
}
