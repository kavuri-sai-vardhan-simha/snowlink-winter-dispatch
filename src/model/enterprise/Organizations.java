package model.enterprise;

/**
 * Names of the four organizations (departments) in SnowLink.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class Organizations {

    /** City Works: resident accounts. */
    public static final String RESIDENT_SERVICES = "Resident Services";
    /** City Works: supervisors; receives hazard reports and salt requests. */
    public static final String ROADS_OPERATIONS = "Roads Operations";
    /** Contractor: dispatchers; receives work orders. */
    public static final String DISPATCH_CENTRE = "Dispatch Centre";
    /** Contractor: plow operators; receives crew assignments. */
    public static final String FIELD_CREWS = "Field Crews";

    private Organizations() {
    }
}
