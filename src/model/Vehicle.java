package model;

/**
 * A plow or salter owned by the contractor.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class Vehicle {

    /** Vehicle types shown in the fleet screen. */
    public static final String[] TYPES = {"Sidewalk Plow", "Road Plow", "Salt Spreader", "Snow Loader"};

    /** Vehicle statuses shown in the fleet screen. */
    public static final String[] STATUSES = {"AVAILABLE", "IN_SERVICE", "MAINTENANCE"};

    private int id;
    private String plate;
    private String vehicleType;
    private String status;
    private int enterpriseId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(int enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    /** @return true if the vehicle can be sent on a job */
    public boolean isAvailable() {
        return "AVAILABLE".equals(status);
    }

    @Override
    public String toString() {
        return plate + " - " + vehicleType;
    }
}
