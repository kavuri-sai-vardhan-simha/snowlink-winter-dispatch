package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import model.UserAccount;
import model.Vehicle;
import model.enterprise.EnterpriseType;
import model.enterprise.Organizations;
import model.role.RoleType;
import model.workrequest.ComplaintRequest;
import model.workrequest.CrewAssignmentRequest;
import model.workrequest.SaltRestockRequest;
import model.workrequest.WorkOrderRequest;
import service.WorkflowService;
import util.PasswordUtil;

/**
 * Loads the starting data the first time SnowLink runs: the two
 * enterprises, their organizations, the 25 wards, demo accounts for the
 * four roles, the fleet, and a few requests in different stages so every
 * screen has something to show.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class DataSeeder {

    /** Password of every demo account. */
    public static final String DEMO_PASSWORD = "snow123";

    private static final String[] WARDS = {"Etobicoke North", "Etobicoke Centre", "Etobicoke-Lakeshore",
        "Parkdale-High Park", "York South-Weston", "York Centre", "Humber River-Black Creek", "Eglinton-Lawrence",
        "Davenport", "Spadina-Fort York", "University-Rosedale", "Toronto-St. Paul's", "Toronto Centre",
        "Toronto-Danforth", "Don Valley West", "Don Valley East", "Don Valley North", "Willowdale",
        "Beaches-East York", "Scarborough Southwest", "Scarborough Centre", "Scarborough-Agincourt",
        "Scarborough North", "Scarborough-Guildwood", "Scarborough-Rouge Park"};

    private DataSeeder() {
    }

    /**
     * Seeds the database if it has no enterprises yet.
     *
     * @throws SQLException on a database error
     */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = DatabaseConnector.getConnection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM enterprise")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
            int city = insert(c, "INSERT INTO enterprise (name, type) VALUES (?, ?)",
                    "City Works Department", EnterpriseType.CITY_WORKS.name());
            int contractor = insert(c, "INSERT INTO enterprise (name, type) VALUES (?, ?)",
                    "FrostLine Snow Services", EnterpriseType.CONTRACTOR.name());
            String org = "INSERT INTO organization (enterprise_id, name) VALUES (?, ?)";
            insert(c, org, city, Organizations.RESIDENT_SERVICES);
            insert(c, org, city, Organizations.ROADS_OPERATIONS);
            insert(c, org, contractor, Organizations.DISPATCH_CENTRE);
            insert(c, org, contractor, Organizations.FIELD_CREWS);
            for (int i = 0; i < WARDS.length; i++) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO ward (id, name) VALUES (?, ?)")) {
                    ps.setInt(1, i + 1);
                    ps.setString(2, WARDS[i]);
                    ps.executeUpdate();
                }
            }
        }
        seedPeopleAndWork();
    }

    private static int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static UserAccount user(String username, String name, String email, String phone, RoleType role,
            String orgName, Integer ward) throws SQLException {
        UserAccount u = new UserAccount();
        u.setUsername(username);
        u.setPasswordHash(PasswordUtil.hash(DEMO_PASSWORD));
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setRoleType(role);
        u.setOrganizationId(new EnterpriseDao().findOrganization(orgName).getId());
        u.setWardId(ward);
        new UserAccountDao().create(u);
        return u;
    }

    private static Vehicle vehicle(String plate, String type, String status, int enterpriseId) throws SQLException {
        Vehicle v = new Vehicle();
        v.setPlate(plate);
        v.setVehicleType(type);
        v.setStatus(status);
        v.setEnterpriseId(enterpriseId);
        new VehicleDao().create(v);
        return v;
    }

    private static ComplaintRequest report(WorkflowService wf, UserAccount resident, int ward, String address,
            String issue, String description) throws SQLException {
        ComplaintRequest c = new ComplaintRequest();
        c.setWardId(ward);
        c.setAddress(address);
        c.setIssueType(issue);
        c.setMessage(description);
        wf.saveReport(resident, c);
        return c;
    }

    private static void seedPeopleAndWork() throws SQLException {
        int contractorId = new EnterpriseDao().findByType(EnterpriseType.CONTRACTOR).getId();

        UserAccount liam = user("resident", "Liam Chen", "liam.chen@example.com", "416-555-0141",
                RoleType.RESIDENT, Organizations.RESIDENT_SERVICES, 12);
        UserAccount aisha = user("aisha", "Aisha Khan", "aisha.khan@example.com", "416-555-0178",
                RoleType.RESIDENT, Organizations.RESIDENT_SERVICES, 14);
        UserAccount maria = user("maria", "Maria Lopez", "maria.lopez@example.com", "647-555-0112",
                RoleType.RESIDENT, Organizations.RESIDENT_SERVICES, 19);
        UserAccount supervisor = user("supervisor", "Daniel Brooks", "d.brooks@cityworks.example.com",
                "416-555-0100", RoleType.CITY_SUPERVISOR, Organizations.ROADS_OPERATIONS, null);
        UserAccount dispatcher = user("dispatcher", "Grace O'Neil", "grace@frostline.example.com",
                "905-555-0190", RoleType.DISPATCHER, Organizations.DISPATCH_CENTRE, null);
        UserAccount marcus = user("operator", "Marcus Reid", "marcus@frostline.example.com", "905-555-0133",
                RoleType.PLOW_OPERATOR, Organizations.FIELD_CREWS, null);
        UserAccount sofia = user("sofia", "Sofia Patel", "sofia@frostline.example.com", "905-555-0157",
                RoleType.PLOW_OPERATOR, Organizations.FIELD_CREWS, null);

        Vehicle p101 = vehicle("FL-101", "Road Plow", "AVAILABLE", contractorId);
        Vehicle p102 = vehicle("FL-102", "Sidewalk Plow", "AVAILABLE", contractorId);
        Vehicle p103 = vehicle("FL-103", "Sidewalk Plow", "AVAILABLE", contractorId);
        vehicle("FL-201", "Salt Spreader", "AVAILABLE", contractorId);
        vehicle("FL-202", "Salt Spreader", "AVAILABLE", contractorId);
        vehicle("FL-301", "Snow Loader", "MAINTENANCE", contractorId);

        WorkflowService wf = new WorkflowService();
        ComplaintRequest c1 = report(wf, liam, 12, "1 Davisville Ave at Yonge St", "Icy sidewalk",
                "Sidewalk outside the subway entrance is a sheet of ice.");
        ComplaintRequest c2 = report(wf, aisha, 14, "455 Danforth Ave", "Unsalted crosswalk",
                "Crosswalk at Chester Ave not salted, people slipping.");
        ComplaintRequest c3 = report(wf, maria, 19, "Kingston Rd & Victoria Park Ave", "Blocked bus stop",
                "Snow bank covers the bus stop pad, wheelchair users cannot board.");
        ComplaintRequest c4 = report(wf, liam, 12, "Merton St between Yonge and Mount Pleasant", "Unplowed street",
                "Side street not plowed since the storm, cars stuck.");
        ComplaintRequest c5 = report(wf, aisha, 14, "Broadview Ave & Gerrard St E", "Blocked fire hydrant",
                "Hydrant fully buried by the city plow windrow.");
        ComplaintRequest c6 = report(wf, maria, 19, "Private laneway behind 120 Main St", "Unplowed street",
                "Laneway behind my building is not cleared.");
        report(wf, liam, 12, "Balliol St & Pailton Cres", "Icy sidewalk",
                "Steep icy slope near the school.");
        report(wf, maria, 20, "Kennedy Rd & Danforth Rd", "Snow bank blocking driveway",
                "Plow left a large snow bank across the seniors' residence driveway.");

        WorkOrderRequest w1 = wf.approveReport(supervisor, c1, "HIGH", "Clear and salt the full sidewalk.");
        WorkOrderRequest w2 = wf.approveReport(supervisor, c2, "MEDIUM", "Salt the crosswalk and curb ramps.");
        WorkOrderRequest w3 = wf.approveReport(supervisor, c3, "HIGH", "Clear the bus stop pad for accessibility.");
        wf.approveReport(supervisor, c4, "MEDIUM", "Plow both lanes of the side street.");
        wf.approveReport(supervisor, c5, "EMERGENCY", "Dig out the hydrant, fire services access.");
        wf.rejectReport(supervisor, c6, "Private laneways are the property owner's responsibility.");

        wf.assignCrew(dispatcher, w1, marcus, p102, "Use the sidewalk plow, then salt.");
        CrewAssignmentRequest a1 = wf.assignmentOf(w1.getId());
        wf.startJob(a1);
        wf.completeJob(a1, "Sidewalk cleared and salted, 0.4 t used.");
        wf.verifyWorkOrder((WorkOrderRequest) new WorkRequestDao().findById(w1.getId()));

        wf.assignCrew(dispatcher, w2, sofia, p103, "Salt crosswalk and both curb ramps.");
        CrewAssignmentRequest a2 = wf.assignmentOf(w2.getId());
        wf.startJob(a2);
        wf.completeJob(a2, "Crosswalk and ramps salted.");

        wf.assignCrew(dispatcher, w3, marcus, p101, "Clear the pad and 10 m either side.");
        wf.startJob(wf.assignmentOf(w3.getId()));

        SaltRestockRequest s1 = new SaltRestockRequest();
        s1.setQuantityTonnes(40);
        s1.setDepot(SaltRestockRequest.DEPOTS[0]);
        s1.setNeededBy(LocalDate.now().plusDays(2));
        s1.setMessage("North Yard below 20% after the weekend storm.");
        wf.saveRestock(dispatcher, s1);
        wf.decideRestock(supervisor, s1, true, "Released 40 t from the city's Leslie St stockpile.");

        SaltRestockRequest s2 = new SaltRestockRequest();
        s2.setQuantityTonnes(25);
        s2.setDepot(SaltRestockRequest.DEPOTS[1]);
        s2.setNeededBy(LocalDate.now().plusDays(4));
        s2.setMessage("Freezing rain forecast for Scarborough, topping up East Yard.");
        wf.saveRestock(dispatcher, s2);
    }
}
