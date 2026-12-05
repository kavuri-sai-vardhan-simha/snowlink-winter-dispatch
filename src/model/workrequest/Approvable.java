package model.workrequest;

/**
 * A request that someone must approve or reject.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public interface Approvable {

    /** @return true while the request is still waiting for a decision */
    boolean isAwaitingDecision();

    /**
     * Approves the request.
     *
     * @param handlerId the user who approved it
     * @param note      the decision note
     */
    void approve(int handlerId, String note);

    /**
     * Rejects the request.
     *
     * @param handlerId the user who rejected it
     * @param note      the reason
     */
    void reject(int handlerId, String note);
}
