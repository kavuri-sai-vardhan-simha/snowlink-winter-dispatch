package model.workrequest;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

/**
 * Life cycle of a work order sent from the city to the contractor (WR2),
 * including sending completed work back.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class WorkOrderRequestTest {

    private WorkOrderRequest order;

    @Before
    public void setUp() {
        order = new WorkOrderRequest();
        order.setMessage("Clear the crosswalk");
    }

    private void runToCompleted() {
        order.assign(5);
        order.markInProgress();
        order.markCompleted("Crosswalk cleared");
    }

    @Test
    public void fullLifeCycleEndsVerified() {
        assertEquals(RequestStatus.SUBMITTED, order.getStatus());
        order.assign(5);
        assertEquals(RequestStatus.ASSIGNED, order.getStatus());
        order.markInProgress();
        assertEquals(RequestStatus.IN_PROGRESS, order.getStatus());
        order.markCompleted("Crosswalk cleared");
        assertEquals(RequestStatus.COMPLETED, order.getStatus());
        assertEquals("Crosswalk cleared", order.getResponseNote());
        order.verify();
        assertEquals(RequestStatus.VERIFIED, order.getStatus());
    }

    @Test
    public void sendBackReturnsOrderToAssignedWithReason() {
        runToCompleted();
        order.sendBack("Ice left at the curb");
        assertEquals(RequestStatus.ASSIGNED, order.getStatus());
        assertNull(order.getResponseNote());
        assertEquals("Clear the crosswalk\n" + SendBack.PREFIX + "Ice left at the curb", order.getMessage());
    }

    @Test
    public void sentBackOrderCanBeCompletedAndVerifiedAgain() {
        runToCompleted();
        order.sendBack("Ice left");
        order.markInProgress();
        order.markCompleted("Re-salted");
        order.verify();
        assertEquals(RequestStatus.VERIFIED, order.getStatus());
    }

    @Test(expected = IllegalStateException.class)
    public void cannotStartBeforeACrewIsAssigned() {
        order.markInProgress();
    }

    @Test(expected = IllegalStateException.class)
    public void cannotVerifyUnfinishedWork() {
        order.assign(5);
        order.verify();
    }

    @Test(expected = IllegalStateException.class)
    public void cannotSendBackAVerifiedOrder() {
        runToCompleted();
        order.verify();
        order.sendBack("too late");
    }
}
