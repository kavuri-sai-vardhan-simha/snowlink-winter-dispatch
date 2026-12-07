package service;

import dao.DatabaseConnector;
import dao.EnterpriseDao;
import dao.VehicleDao;
import dao.WorkRequestDao;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.UserAccount;
import model.Vehicle;
import model.enterprise.Organizations;
import model.workrequest.ComplaintRequest;
import model.workrequest.CrewAssignmentRequest;
import model.workrequest.RequestStatus;
import model.workrequest.RequestType;
import model.workrequest.SaltRestockRequest;
import model.workrequest.WorkOrderRequest;
import model.workrequest.WorkRequest;
import util.Validator;

/**
 * Moves work requests through their life cycle. Steps that change more
 * than one row (for example approving a report also creates a work
 * order) run in one database transaction, so the data never ends up
 * half-updated.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class WorkflowService {

    private final WorkRequestDao requestDao = new WorkRequestDao();
    private final VehicleDao vehicleDao = new VehicleDao();
    private final EnterpriseDao enterpriseDao = new EnterpriseDao();

    /** A step that runs inside a transaction. */
    @FunctionalInterface
    private interface TxStep {
        void run(Connection c) throws SQLException;
    }

    private void inTransaction(TxStep step) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection()) {
            c.setAutoCommit(false);
            try {
                step.run(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------------ reads

    /**
     * @param type the request type
     * @return all requests of that type, cast to the given class
     * @param <T> the request class
     * @param cls the request class
     * @throws SQLException on a database error
     */
    public <T extends WorkRequest> List<T> list(RequestType type, Class<T> cls) throws SQLException {
        return cast(requestDao.findByType(type), cls);
    }

    public List<ComplaintRequest> complaintsOf(UserAccount resident) throws SQLException {
        return cast(requestDao.findBySender(RequestType.COMPLAINT, resident.getId()), ComplaintRequest.class);
    }

    public List<CrewAssignmentRequest> assignmentsOf(UserAccount operator) throws SQLException {
        return cast(requestDao.findByReceiver(RequestType.CREW_ASSIGNMENT, operator.getId()),
                CrewAssignmentRequest.class);
    }

    /**
     * @param workOrderId the work order
     * @return its crew assignment, or null if none yet
     * @throws SQLException on a database error
     */
    public CrewAssignmentRequest assignmentOf(int workOrderId) throws SQLException {
        List<WorkRequest> list = requestDao.findByParent(RequestType.CREW_ASSIGNMENT, workOrderId);
        return list.isEmpty() ? null : (CrewAssignmentRequest) list.get(list.size() - 1);
    }

    private static <T extends WorkRequest> List<T> cast(List<WorkRequest> list, Class<T> cls) {
        List<T> out = new ArrayList<>();
        for (WorkRequest r : list) {
            out.add(cls.cast(r));
        }
        return out;
    }

    // ------------------------------------------------- 1. hazard reports (resident -> city)

    private String validateReport(ComplaintRequest c) {
        return Validator.first(
                c.getWardId() <= 0 ? "Please select the ward." : null,
                Validator.length(c.getAddress(), "Address", 5, 150),
                c.getIssueType() == null ? "Please select the issue type." : null,
                c.getMessage() != null && c.getMessage().length() > 500 ? "Description must be 500 characters or fewer." : null);
    }

    /**
     * Creates or updates a resident's hazard report.
     *
     * @param resident the resident
     * @param c        the report (id 0 for a new one)
     * @return an error message, or null if saved
     * @throws SQLException on a database error
     */
    public String saveReport(UserAccount resident, ComplaintRequest c) throws SQLException {
        String error = validateReport(c);
        if (error != null) {
            return error;
        }
        if (c.getId() == 0) {
            c.setSenderId(resident.getId());
            c.setReceiverOrgId(enterpriseDao.findOrganization(Organizations.ROADS_OPERATIONS).getId());
            requestDao.create(c);
        } else {
            ComplaintRequest saved = (ComplaintRequest) requestDao.findById(c.getId());
            if (saved == null || !saved.isEditable()) {
                return "This report is already being handled by the city and can no longer be changed.";
            }
            requestDao.update(c);
        }
        return null;
    }

    /**
     * Withdraws (deletes) a report the city has not acted on yet.
     *
     * @param c the report
     * @return an error message, or null if deleted
     * @throws SQLException on a database error
     */
    public String withdrawReport(ComplaintRequest c) throws SQLException {
        ComplaintRequest saved = (ComplaintRequest) requestDao.findById(c.getId());
        if (saved == null || !saved.isEditable()) {
            return "Only reports that are still SUBMITTED can be withdrawn.";
        }
        requestDao.delete(c.getId());
        return null;
    }

    /**
     * City supervisor approves a report: the report becomes APPROVED and a
     * work order is sent to the contractor (inter-enterprise).
     *
     * @param supervisor   the city supervisor
     * @param c            the report
     * @param priority     the priority decided by the city
     * @param instructions instructions for the contractor
     * @return the new work order
     * @throws SQLException on a database error
     */
    public WorkOrderRequest approveReport(UserAccount supervisor, ComplaintRequest c, String priority,
            String instructions) throws SQLException {
        WorkOrderRequest wo = new WorkOrderRequest();
        inTransaction(con -> {
            c.setPriority(priority);
            c.approve(supervisor.getId(), "Work order sent to contractor. " + instructions);
            requestDao.update(con, c);
            wo.copyLocationFrom(c);
            wo.setParentId(c.getId());
            wo.setSenderId(supervisor.getId());
            wo.setReceiverOrgId(enterpriseDao.findOrganization(Organizations.DISPATCH_CENTRE).getId());
            wo.setMessage(instructions);
            requestDao.create(con, wo);
        });
        return wo;
    }

    public void rejectReport(UserAccount supervisor, ComplaintRequest c, String reason) throws SQLException {
        c.reject(supervisor.getId(), reason);
        requestDao.update(c);
    }

    // ------------------------------------------- 2. work orders (city -> contractor)

    /**
     * City supervisor confirms the location is clear: the work order is
     * VERIFIED and the resident's report RESOLVED.
     *
     * @param wo the completed work order
     * @throws SQLException on a database error
     */
    public void verifyWorkOrder(WorkOrderRequest wo) throws SQLException {
        inTransaction(con -> {
            wo.verify();
            requestDao.update(con, wo);
            if (wo.getParentId() != null) {
                ComplaintRequest report = (ComplaintRequest) requestDao.findById(wo.getParentId());
                if (report != null) {
                    report.resolve();
                    requestDao.update(con, report);
                }
            }
        });
    }

    /**
     * City supervisor does not accept completed work: the work order and
     * its crew job go back to ASSIGNED for the same operator, and the
     * vehicle is put back in service.
     *
     * @param wo     the completed work order
     * @param reason why the work was not accepted (required)
     * @throws SQLException on a database error
     */
    public void sendBackWorkOrder(WorkOrderRequest wo, String reason) throws SQLException {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Write the reason for sending the work order back.");
        }
        if (reason.trim().length() > 500) {
            throw new IllegalArgumentException("The reason can be at most 500 characters.");
        }
        if (wo.getStatus() != RequestStatus.COMPLETED) {
            throw new IllegalStateException("Only a COMPLETED work order can be sent back. Work order #"
                    + wo.getId() + " is " + wo.getStatus() + ".");
        }
        CrewAssignmentRequest a = assignmentOf(wo.getId());
        if (a == null) {
            throw new IllegalStateException("Work order #" + wo.getId() + " has no crew job to send back.");
        }
        Vehicle v = a.getVehicleId() == null ? null : vehicleDao.findById(a.getVehicleId());
        if (v != null && !v.isAvailable()) {
            throw new IllegalStateException("Vehicle " + v.getPlate() + " is " + v.getStatus()
                    + " right now. Send the order back when it is available again.");
        }
        inTransaction(con -> {
            wo.sendBack(reason);
            requestDao.update(con, wo);
            a.reopen(reason);
            requestDao.update(con, a);
            if (v != null) {
                v.setStatus("IN_SERVICE");
                vehicleDao.update(con, v);
            }
        });
    }

    // --------------------------------------- 3. crew assignments (dispatcher -> operator)

    /**
     * Dispatcher sends an operator and a vehicle to a work order.
     *
     * @param dispatcher   the dispatcher
     * @param wo           the work order (must be SUBMITTED)
     * @param operator     the plow operator
     * @param vehicle      an available vehicle
     * @param instructions notes for the operator
     * @throws SQLException on a database error
     */
    public void assignCrew(UserAccount dispatcher, WorkOrderRequest wo, UserAccount operator, Vehicle vehicle,
            String instructions) throws SQLException {
        Vehicle fresh = vehicleDao.findById(vehicle.getId());
        if (fresh == null || !fresh.isAvailable()) {
            throw new IllegalStateException("Vehicle " + vehicle.getPlate() + " is no longer available.");
        }
        inTransaction(con -> {
            wo.assign(dispatcher.getId());
            requestDao.update(con, wo);
            CrewAssignmentRequest a = new CrewAssignmentRequest();
            a.copyLocationFrom(wo);
            a.setParentId(wo.getId());
            a.setSenderId(dispatcher.getId());
            a.setReceiverId(operator.getId());
            a.setReceiverOrgId(operator.getOrganizationId());
            a.setVehicleId(fresh.getId());
            a.setMessage(instructions);
            requestDao.create(con, a);
            fresh.setStatus("IN_SERVICE");
            vehicleDao.update(con, fresh);
        });
    }

    /**
     * Operator starts a job: the assignment and its work order become IN_PROGRESS.
     *
     * @param a the assignment
     * @throws SQLException on a database error
     */
    public void startJob(CrewAssignmentRequest a) throws SQLException {
        inTransaction(con -> {
            a.start();
            requestDao.update(con, a);
            WorkOrderRequest wo = (WorkOrderRequest) requestDao.findById(a.getParentId());
            wo.markInProgress();
            requestDao.update(con, wo);
        });
    }

    /**
     * Operator finishes a job: the assignment and work order become
     * COMPLETED and the vehicle is available again.
     *
     * @param a    the assignment
     * @param note what was done
     * @throws SQLException on a database error
     */
    public void completeJob(CrewAssignmentRequest a, String note) throws SQLException {
        inTransaction(con -> {
            a.complete(note);
            requestDao.update(con, a);
            WorkOrderRequest wo = (WorkOrderRequest) requestDao.findById(a.getParentId());
            wo.markCompleted(note);
            requestDao.update(con, wo);
            if (a.getVehicleId() != null) {
                Vehicle v = vehicleDao.findById(a.getVehicleId());
                if (v != null) {
                    v.setStatus("AVAILABLE");
                    vehicleDao.update(con, v);
                }
            }
        });
    }

    // ------------------------------------------- 4. salt restock (contractor -> city)

    /**
     * Creates or updates a salt restock request.
     *
     * @param dispatcher the dispatcher
     * @param s          the request (id 0 for a new one)
     * @return an error message, or null if saved
     * @throws SQLException on a database error
     */
    public String saveRestock(UserAccount dispatcher, SaltRestockRequest s) throws SQLException {
        String error = Validator.first(
                s.getQuantityTonnes() < 1 || s.getQuantityTonnes() > 500 ? "Quantity must be 1-500 tonnes." : null,
                s.getDepot() == null ? "Please select the depot." : null,
                s.getNeededBy() == null ? "Please pick the date the salt is needed by." : null,
                s.getNeededBy() != null && s.getNeededBy().isBefore(LocalDate.now()) ? "The needed-by date cannot be in the past." : null,
                Validator.length(s.getMessage(), "Reason", 5, 500));
        if (error != null) {
            return error;
        }
        if (s.getId() == 0) {
            s.setSenderId(dispatcher.getId());
            s.setReceiverOrgId(enterpriseDao.findOrganization(Organizations.ROADS_OPERATIONS).getId());
            requestDao.create(s);
        } else {
            SaltRestockRequest saved = (SaltRestockRequest) requestDao.findById(s.getId());
            if (saved == null || !saved.isEditable()) {
                return "The city has already decided on this request, so it can no longer be changed.";
            }
            requestDao.update(s);
        }
        return null;
    }

    public String withdrawRestock(SaltRestockRequest s) throws SQLException {
        SaltRestockRequest saved = (SaltRestockRequest) requestDao.findById(s.getId());
        if (saved == null || !saved.isEditable()) {
            return "Only requests that are still SUBMITTED can be withdrawn.";
        }
        requestDao.delete(s.getId());
        return null;
    }

    public void decideRestock(UserAccount supervisor, SaltRestockRequest s, boolean approve, String note)
            throws SQLException {
        if (approve) {
            s.approve(supervisor.getId(), note);
        } else {
            s.reject(supervisor.getId(), note);
        }
        requestDao.update(s);
    }
}
