package model.workrequest;

/**
 * A request that is worked on and then finished.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public interface Completable {

    /** Marks the work as started. */
    void start();

    /**
     * Marks the work as finished.
     *
     * @param note what was done
     */
    void complete(String note);
}
