package model.role;

import static org.junit.Assert.*;

import model.enterprise.EnterpriseType;
import org.junit.Test;

/**
 * The 4 roles: 2 normal and 2 admin, split across the 2 enterprises.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class RoleTypeTest {

    @Test
    public void twoAdminAndTwoNormalRoles() {
        int admins = 0;
        for (RoleType r : RoleType.values()) {
            if (r.isAdmin()) {
                admins++;
            }
        }
        assertEquals(4, RoleType.values().length);
        assertEquals(2, admins);
    }

    @Test
    public void eachEnterpriseHasOneAdminAndOneNormalRole() {
        assertTrue(RoleType.CITY_SUPERVISOR.isAdmin());
        assertFalse(RoleType.RESIDENT.isAdmin());
        assertEquals(EnterpriseType.CITY_WORKS, RoleType.CITY_SUPERVISOR.getEnterpriseType());
        assertEquals(EnterpriseType.CITY_WORKS, RoleType.RESIDENT.getEnterpriseType());
        assertTrue(RoleType.DISPATCHER.isAdmin());
        assertFalse(RoleType.PLOW_OPERATOR.isAdmin());
        assertEquals(EnterpriseType.CONTRACTOR, RoleType.DISPATCHER.getEnterpriseType());
        assertEquals(EnterpriseType.CONTRACTOR, RoleType.PLOW_OPERATOR.getEnterpriseType());
    }

    @Test
    public void createRoleIsPolymorphic() {
        for (RoleType r : RoleType.values()) {
            Role role = r.createRole();
            assertNotNull(role);
            assertEquals(r, role.getType());
        }
    }
}
