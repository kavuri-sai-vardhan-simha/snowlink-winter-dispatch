package model.workrequest;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

/**
 * Life cycle of a crew assignment from the dispatcher to a plow operator (WR3).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class CrewAssignmentRequestTest {

    private CrewAssignmentRequest job;

    @Before
    public void setUp() {
        job = new CrewAssignmentRequest();
    }

    @Test
    public void newJobStartsAssigned() {
        assertEquals(RequestStatus.ASSIGNED, job.getStatus());
        assertEquals(RequestType.CREW_ASSIGNMENT, job.getType());
    }

    @Test
    public void startThenComplete() {
        job.start();
        assertEquals(RequestStatus.IN_PROGRESS, job.getStatus());
        job.complete("Plowed and salted");
        assertEquals(RequestStatus.COMPLETED, job.getStatus());
        assertEquals("Plowed and salted", job.getResponseNote());
        assertNotNull(job.getResolvedAt());
    }

    @Test
    public void reopenClearsCompletion() {
        job.start();
        job.complete("Done");
        job.reopen("Missed the ramp");
        assertEquals(RequestStatus.ASSIGNED, job.getStatus());
        assertNull(job.getResponseNote());
        assertNull(job.getResolvedAt());
        assertTrue(job.getMessage().endsWith(SendBack.PREFIX + "Missed the ramp"));
    }

    @Test(expected = IllegalStateException.class)
    public void cannotCompleteBeforeStarting() {
        job.complete("Done");
    }

    @Test(expected = IllegalStateException.class)
    public void cannotStartTwice() {
        job.start();
        job.start();
    }

    @Test(expected = IllegalStateException.class)
    public void cannotReopenAnUnfinishedJob() {
        job.reopen("not done");
    }
}
