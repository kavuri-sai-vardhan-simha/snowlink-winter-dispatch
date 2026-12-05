package model.workrequest;

/**
 * WORK REQUEST 3 - the contractor's dispatcher sends a plow operator and
 * a vehicle to a work order. The operator starts and completes the job.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class CrewAssignmentRequest extends FieldRequest implements Completable {

    private Integer vehicleId;
    private String vehiclePlate;

    /** A new crew assignment starts as ASSIGNED: the dispatcher has already chosen the crew. */
    public CrewAssignmentRequest() {
        setStatus(RequestStatus.ASSIGNED);
    }

    @Override
    public RequestType getType() {
        return RequestType.CREW_ASSIGNMENT;
    }

    @Override
    public void start() {
        requireStatus("start", RequestStatus.ASSIGNED);
        setStatus(RequestStatus.IN_PROGRESS);
    }

    @Override
    public void complete(String note) {
        requireStatus("complete", RequestStatus.IN_PROGRESS);
        setStatus(RequestStatus.COMPLETED);
        setResponseNote(note);
        markResolved();
    }

    public Integer getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }
}
