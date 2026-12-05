package service;

import model.UserAccount;

/**
 * Holds the signed-in user (Singleton pattern: one session per running
 * application).
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class Session {

    private static final Session INSTANCE = new Session();

    private UserAccount currentUser;

    private Session() {
    }

    /** @return the single session object */
    public static Session getInstance() {
        return INSTANCE;
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }

    public void signIn(UserAccount user) {
        currentUser = user;
    }

    public void signOut() {
        currentUser = null;
    }
}
