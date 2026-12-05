package model.workrequest;

import java.time.LocalDateTime;

/**
 * Base class of every request that moves between users and enterprises.
 * Subclasses add their own fields and decide which status changes are
 * allowed.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public abstract class WorkRequest {

    private int id;
    private RequestStatus status = RequestStatus.SUBMITTED;
    private int senderId;
    private Integer receiverId;
    private int receiverOrgId;
    private Integer parentId;
    private String message;
    private String responseNote;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    // display values joined by the DAO
    private String senderName;
    private String receiverName;

    /** @return which kind of request this is */
    public abstract RequestType getType();

    /**
     * Checks that the request is in one of the given statuses before a
     * change is made.
     *
     * @param action  what the caller is trying to do (for the error message)
     * @param allowed the statuses the action is allowed from
     */
    protected void requireStatus(String action, RequestStatus... allowed) {
        for (RequestStatus s : allowed) {
            if (status == s) {
                return;
            }
        }
        throw new IllegalStateException("Cannot " + action + " a " + getType().getLabel().toLowerCase()
                + " that is " + status + ".");
    }

    /** Marks the request as finished now. */
    protected void markResolved() {
        resolvedAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public int getReceiverOrgId() {
        return receiverOrgId;
    }

    public void setReceiverOrgId(int receiverOrgId) {
        this.receiverOrgId = receiverOrgId;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getResponseNote() {
        return responseNote;
    }

    public void setResponseNote(String responseNote) {
        this.responseNote = responseNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    @Override
    public String toString() {
        return getType().getLabel() + " #" + id + " (" + status + ")";
    }
}
