package ui.common;

/**
 * A screen that can reload its data from the database (called when the
 * user switches to its tab).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public interface Refreshable {

    /** Reloads the screen's data. */
    void refresh();
}
