package model.enterprise;

/**
 * A department inside an enterprise, e.g. the city's 311 Service Desk
 * or the contractor's Dispatch Centre. Work requests are addressed to
 * organizations.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class Organization {

    private int id;
    private int enterpriseId;
    private String name;

    public Organization(int id, int enterpriseId, String name) {
        this.id = id;
        this.enterpriseId = enterpriseId;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public int getEnterpriseId() {
        return enterpriseId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
