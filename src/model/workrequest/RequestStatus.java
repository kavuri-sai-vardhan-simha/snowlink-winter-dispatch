package model.workrequest;

/**
 * Every status a work request can be in. Each request type uses the
 * subset that fits its life cycle.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public enum RequestStatus {
    SUBMITTED, APPROVED, REJECTED, ASSIGNED, IN_PROGRESS, COMPLETED, VERIFIED, RESOLVED
}
