package model.workrequest;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

/**
 * Life cycle of a resident's hazard report (WR1).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class ComplaintRequestTest {

    private ComplaintRequest report;

    @Before
    public void setUp() {
        report = new ComplaintRequest();
    }

    @Test
    public void newReportIsSubmittedAndEditable() {
        assertEquals(RequestStatus.SUBMITTED, report.getStatus());
        assertTrue(report.isEditable());
        assertTrue(report.isAwaitingDecision());
        assertEquals(RequestType.COMPLAINT, report.getType());
    }

    @Test
    public void approveRecordsSupervisorAndNote() {
        report.approve(4, "Salt the bus stop");
        assertEquals(RequestStatus.APPROVED, report.getStatus());
        assertEquals(Integer.valueOf(4), report.getReceiverId());
        assertEquals("Salt the bus stop", report.getResponseNote());
        assertFalse(report.isEditable());
        assertNull("still open until the work is verified", report.getResolvedAt());
    }

    @Test
    public void rejectClosesTheReport() {
        report.reject(4, "Private property");
        assertEquals(RequestStatus.REJECTED, report.getStatus());
        assertNotNull(report.getResolvedAt());
    }

    @Test
    public void resolveAfterApproval() {
        report.approve(4, "ok");
        report.resolve();
        assertEquals(RequestStatus.RESOLVED, report.getStatus());
        assertNotNull(report.getResolvedAt());
    }

    @Test(expected = IllegalStateException.class)
    public void cannotApproveTwice() {
        report.approve(4, "ok");
        report.approve(4, "again");
    }

    @Test(expected = IllegalStateException.class)
    public void cannotRejectAnApprovedReport() {
        report.approve(4, "ok");
        report.reject(4, "no");
    }

    @Test(expected = IllegalStateException.class)
    public void cannotResolveASubmittedReport() {
        report.resolve();
    }
}
