package model.workrequest;

/**
 * A request about a place in the city: it has a ward, a street address,
 * an issue type and a priority. Hazard reports, work orders and crew
 * assignments are all field requests.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public abstract class FieldRequest extends WorkRequest {

    /** Issue types a resident can report. */
    public static final String[] ISSUE_TYPES = {"Unplowed street", "Icy sidewalk", "Blocked bus stop",
        "Snow bank blocking driveway", "Unsalted crosswalk", "Blocked fire hydrant"};

    /** Priorities set by the city. */
    public static final String[] PRIORITIES = {"LOW", "MEDIUM", "HIGH", "EMERGENCY"};

    private int wardId;
    private String wardName;
    private String address;
    private String issueType;
    private String priority = "MEDIUM";

    /**
     * Copies the location details from another field request
     * (used when one request creates the next one in the chain).
     *
     * @param other the request to copy from
     */
    public void copyLocationFrom(FieldRequest other) {
        wardId = other.wardId;
        wardName = other.wardName;
        address = other.address;
        issueType = other.issueType;
        priority = other.priority;
    }

    public int getWardId() {
        return wardId;
    }

    public void setWardId(int wardId) {
        this.wardId = wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
