package model.workrequest;

/**
 * WORK REQUEST 2 (inter-enterprise) - the City Works Department orders
 * the contractor to clear a location. Life cycle:
 * SUBMITTED - ASSIGNED (crew sent) - IN_PROGRESS - COMPLETED - VERIFIED (city sign-off).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class WorkOrderRequest extends FieldRequest {

    @Override
    public RequestType getType() {
        return RequestType.WORK_ORDER;
    }

    /**
     * Records that the dispatcher has sent a crew.
     *
     * @param dispatcherId the dispatcher who assigned the crew
     */
    public void assign(int dispatcherId) {
        requireStatus("assign a crew to", RequestStatus.SUBMITTED);
        setStatus(RequestStatus.ASSIGNED);
        setReceiverId(dispatcherId);
    }

    /** Records that the crew has started work. */
    public void markInProgress() {
        requireStatus("start", RequestStatus.ASSIGNED);
        setStatus(RequestStatus.IN_PROGRESS);
    }

    /**
     * Records that the crew has finished.
     *
     * @param note the operator's completion note
     */
    public void markCompleted(String note) {
        requireStatus("complete", RequestStatus.IN_PROGRESS);
        setStatus(RequestStatus.COMPLETED);
        setResponseNote(note);
    }

    /** The city supervisor confirms the location is clear. */
    public void verify() {
        requireStatus("verify", RequestStatus.COMPLETED);
        setStatus(RequestStatus.VERIFIED);
        markResolved();
    }
}
