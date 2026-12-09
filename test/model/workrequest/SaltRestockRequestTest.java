package model.workrequest;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

/**
 * Life cycle of a salt restock request from the contractor to the city (WR4).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class SaltRestockRequestTest {

    private SaltRestockRequest request;

    @Before
    public void setUp() {
        request = new SaltRestockRequest();
        request.setQuantityTonnes(40);
    }

    @Test
    public void approveClosesWithNote() {
        assertTrue(request.isAwaitingDecision());
        request.approve(4, "Released 40 t");
        assertEquals(RequestStatus.APPROVED, request.getStatus());
        assertEquals("Released 40 t", request.getResponseNote());
        assertNotNull(request.getResolvedAt());
        assertFalse(request.isAwaitingDecision());
    }

    @Test
    public void rejectClosesWithNote() {
        request.reject(4, "Use the East Yard stock");
        assertEquals(RequestStatus.REJECTED, request.getStatus());
        assertNotNull(request.getResolvedAt());
    }

    @Test(expected = IllegalStateException.class)
    public void cannotDecideTwice() {
        request.approve(4, "ok");
        request.reject(4, "no");
    }
}
