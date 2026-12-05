package util;

/**
 * Input checks shared by every form. Each method returns an error
 * message, or null when the value is valid.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class Validator {

    private Validator() {
    }

    public static String required(String value, String field) {
        return value == null || value.isBlank() ? field + " is required." : null;
    }

    public static String length(String value, String field, int min, int max) {
        String r = required(value, field);
        if (r != null) {
            return r;
        }
        int n = value.trim().length();
        return n < min || n > max ? field + " must be " + min + "-" + max + " characters." : null;
    }

    public static String username(String value) {
        if (value == null || !value.matches("[a-z][a-z0-9_]{3,19}")) {
            return "Username must be 4-20 characters: lowercase letters, digits or _ (starting with a letter).";
        }
        return null;
    }

    public static String password(String value) {
        if (value == null || value.length() < 6 || value.length() > 40) {
            return "Password must be 6-40 characters.";
        }
        return null;
    }

    public static String fullName(String value) {
        if (value == null || !value.trim().matches("[A-Za-z][A-Za-z .'-]{1,59}")) {
            return "Full name must be 2-60 letters (spaces, . ' - allowed).";
        }
        return null;
    }

    public static String email(String value) {
        if (value == null || !value.trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+") || value.length() > 100) {
            return "Please enter a valid email, e.g. name@example.com.";
        }
        return null;
    }

    public static String phone(String value) {
        if (value == null || !value.matches("\\d{3}-\\d{3}-\\d{4}")) {
            return "Please enter a 10-digit phone number, e.g. 416-555-0123.";
        }
        return null;
    }

    public static String plate(String value) {
        if (value == null || !value.trim().toUpperCase().matches("[A-Z0-9][A-Z0-9 -]{1,9}")) {
            return "Plate must be 2-10 letters, digits, spaces or dashes.";
        }
        return null;
    }

    /**
     * Returns the first error in the list, or null if all are valid.
     *
     * @param errors results of the individual checks
     * @return the first non-null message
     */
    public static String first(String... errors) {
        for (String e : errors) {
            if (e != null) {
                return e;
            }
        }
        return null;
    }
}
