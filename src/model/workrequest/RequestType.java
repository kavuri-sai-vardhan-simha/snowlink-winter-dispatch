package model.workrequest;

/**
 * The four work requests that move through SnowLink. Two of them cross
 * from one enterprise to the other.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public enum RequestType {
    /** Resident to City Works (311 Service Desk). */
    COMPLAINT("Hazard Report", false),
    /** City Works to Contractor (inter-enterprise). */
    WORK_ORDER("Work Order", true),
    /** Contractor dispatcher to plow operator. */
    CREW_ASSIGNMENT("Crew Assignment", false),
    /** Contractor to City Works (inter-enterprise). */
    SALT_RESTOCK("Salt Restock Request", true);

    private final String label;
    private final boolean interEnterprise;

    RequestType(String label, boolean interEnterprise) {
        this.label = label;
        this.interEnterprise = interEnterprise;
    }

    public String getLabel() {
        return label;
    }

    /** @return true if the request travels between the two enterprises */
    public boolean isInterEnterprise() {
        return interEnterprise;
    }

    /** @return a new, empty request of the matching subclass */
    public WorkRequest newRequest() {
        return switch (this) {
            case COMPLAINT -> new ComplaintRequest();
            case WORK_ORDER -> new WorkOrderRequest();
            case CREW_ASSIGNMENT -> new CrewAssignmentRequest();
            case SALT_RESTOCK -> new SaltRestockRequest();
        };
    }
}
