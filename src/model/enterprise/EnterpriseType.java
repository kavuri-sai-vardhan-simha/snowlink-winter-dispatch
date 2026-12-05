package model.enterprise;

/**
 * The two kinds of enterprise that work together in SnowLink.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public enum EnterpriseType {
    /** The city's public works department: receives resident reports and issues work orders. */
    CITY_WORKS("City Works Department"),
    /** The private snow-removal company: receives work orders and sends out plow crews. */
    CONTRACTOR("Snow-Removal Contractor");

    private final String label;

    EnterpriseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
