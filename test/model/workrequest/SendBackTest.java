package model.workrequest;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * @author Sai Vardhan Simha Kavuri
 */
public class SendBackTest {

    @Test
    public void appendsOnANewLine() {
        assertEquals("Salt it\n" + SendBack.PREFIX + "Still icy", SendBack.append("Salt it", "Still icy"));
    }

    @Test
    public void emptyMessageGivesJustTheNote() {
        assertEquals(SendBack.PREFIX + "Still icy", SendBack.append(null, "Still icy"));
        assertEquals(SendBack.PREFIX + "Still icy", SendBack.append("  ", "Still icy"));
    }

    @Test
    public void reasonIsTrimmed() {
        assertEquals(SendBack.PREFIX + "Still icy", SendBack.append(null, "  Still icy  "));
    }
}
