package util;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * @author Sai Vardhan Simha Kavuri
 */
public class PasswordUtilTest {

    @Test
    public void knownSha256Value() {
        assertEquals("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08", PasswordUtil.hash("test"));
    }

    @Test
    public void sameInputSameHashDifferentInputDifferentHash() {
        assertEquals(PasswordUtil.hash("snow123"), PasswordUtil.hash("snow123"));
        assertNotEquals(PasswordUtil.hash("snow123"), PasswordUtil.hash("snow124"));
        assertEquals(64, PasswordUtil.hash("snow123").length());
    }

    @Test
    public void plainPasswordIsNotStored() {
        assertFalse(PasswordUtil.hash("snow123").contains("snow123"));
    }
}
