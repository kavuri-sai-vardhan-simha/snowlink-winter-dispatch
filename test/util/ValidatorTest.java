package util;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Input rules used by every form.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class ValidatorTest {

    @Test
    public void requiredAndLength() {
        assertNotNull(Validator.required("  ", "Address"));
        assertNull(Validator.required("1 Yonge St", "Address"));
        assertNotNull(Validator.length("ab", "Address", 5, 120));
        assertNull(Validator.length("1 Yonge St", "Address", 5, 120));
    }

    @Test
    public void username() {
        assertNull(Validator.username("resident"));
        assertNull(Validator.username("plow_op2"));
        assertNotNull(Validator.username("abc"));
        assertNotNull(Validator.username("Resident"));
        assertNotNull(Validator.username("2fast"));
        assertNotNull(Validator.username(null));
    }

    @Test
    public void password() {
        assertNull(Validator.password("snow123"));
        assertNotNull(Validator.password("abc"));
        assertNotNull(Validator.password("x".repeat(41)));
        assertNotNull(Validator.password(null));
    }

    @Test
    public void emailAndPhone() {
        assertNull(Validator.email("liam.chen@example.com"));
        assertNotNull(Validator.email("liam.chen@"));
        assertNotNull(Validator.email("no-at-sign.com"));
        assertNull(Validator.phone("416-555-0123"));
        assertNotNull(Validator.phone("4165550123"));
        assertNotNull(Validator.phone("416-555-012"));
    }

    @Test
    public void fullNameAndPlate() {
        assertNull(Validator.fullName("Grace O'Neil"));
        assertNotNull(Validator.fullName("J"));
        assertNotNull(Validator.fullName("R2D2"));
        assertNull(Validator.plate("FL-104"));
        assertNotNull(Validator.plate("F"));
        assertNotNull(Validator.plate("FL_104"));
    }

    @Test
    public void firstReturnsFirstError() {
        assertNull(Validator.first(null, null));
        assertEquals("a", Validator.first(null, "a", "b"));
    }
}
