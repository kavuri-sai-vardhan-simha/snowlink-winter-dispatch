package model.workrequest;

import java.time.LocalDate;

/**
 * WORK REQUEST 4 (inter-enterprise) - the contractor asks the City Works
 * Department to release road salt from the city's stockpile to one of
 * the contractor's depots. The city supervisor approves or rejects it.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class SaltRestockRequest extends WorkRequest implements Approvable {

    /** Contractor salt depots. */
    public static final String[] DEPOTS = {"North Yard - Finch Ave", "East Yard - Ellesmere Rd",
        "West Yard - Kipling Ave", "Central Yard - Commissioners St"};

    private int quantityTonnes;
    private String depot;
    private LocalDate neededBy;

    @Override
    public RequestType getType() {
        return RequestType.SALT_RESTOCK;
    }

    /** @return true while the contractor may still edit or withdraw it */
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
        markResolved();
    }

    @Override
    public void reject(int handlerId, String note) {
        requireStatus("reject", RequestStatus.SUBMITTED);
        setStatus(RequestStatus.REJECTED);
        setReceiverId(handlerId);
        setResponseNote(note);
        markResolved();
    }

    public int getQuantityTonnes() {
        return quantityTonnes;
    }

    public void setQuantityTonnes(int quantityTonnes) {
        this.quantityTonnes = quantityTonnes;
    }

    public String getDepot() {
        return depot;
    }

    public void setDepot(String depot) {
        this.depot = depot;
    }

    public LocalDate getNeededBy() {
        return neededBy;
    }

    public void setNeededBy(LocalDate neededBy) {
        this.neededBy = neededBy;
    }
}
