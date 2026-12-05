package model.workrequest;

/**
 * WORK REQUEST 1 - a resident reports a winter hazard to the City Works
 * 311 Service Desk. The city supervisor approves it (which creates a work
 * order) or rejects it; it is resolved when the work order is verified.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class ComplaintRequest extends FieldRequest implements Approvable {

    @Override
    public RequestType getType() {
        return RequestType.COMPLAINT;
    }

    /** @return true while the resident may still edit or withdraw the report */
    public boolean isEditable() {
        return getStatus() == RequestStatus.SUBMITTED;
    }

    @Override
    public boolean isAwaitingDecision() {
        return getStatus() == RequestStatus.SUBMITTED;
    }

    @Override
    public void approve(int handlerId, String note) {
        requireStatus("approve", RequestStatus.SUBMITTED);
        setStatus(RequestStatus.APPROVED);
        setReceiverId(handlerId);
        setResponseNote(note);
    }

    @Override
    public void reject(int handlerId, String note) {
        requireStatus("reject", RequestStatus.SUBMITTED);
        setStatus(RequestStatus.REJECTED);
        setReceiverId(handlerId);
        setResponseNote(note);
        markResolved();
    }

    /** Closes the report once the clearing work has been verified. */
    public void resolve() {
        requireStatus("resolve", RequestStatus.APPROVED);
        setStatus(RequestStatus.RESOLVED);
        markResolved();
    }
}
