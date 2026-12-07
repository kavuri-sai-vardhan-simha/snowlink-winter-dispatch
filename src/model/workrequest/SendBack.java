package model.workrequest;

/**
 * Builds the note that is added to a work order and its crew job when the
 * city sends completed work back to the contractor.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class SendBack {

    /** Text that starts every send-back note. */
    public static final String PREFIX = "Sent back by the city: ";

    private SendBack() {
    }

    /**
     * @param message the current message (may be null or empty)
     * @param reason  the supervisor's reason
     * @return the message with the send-back reason added on a new line
     */
    public static String append(String message, String reason) {
        String note = PREFIX + reason.trim();
        return message == null || message.isBlank() ? note : message + "\n" + note;
    }
}
