package model;

/**
 * One of the city's 25 wards, used to locate reports and to group them
 * on the dashboard.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class Ward {

    private final int id;
    private final String name;

    public Ward(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
