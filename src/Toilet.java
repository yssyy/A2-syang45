package src;

/**
 * Represents a toilet facility in the park that can be inspected by staff.
 *
 * @author Shiyuan Yang
 */
public class Toilet implements Inspectable {
    private String location;
    private boolean closedForInspection;
    private String lastOutcome;

    /**
     * Creates a Toilet facility at a specific location.
     *
     * @param location where the toilet is located
     */
    public Toilet(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet location cannot be empty.");
        }
        this.location = location.trim();
        this.closedForInspection = false;
        this.lastOutcome = "Not inspected yet";
    }

    public String getLocation() {
        return location;
    }

    @Override
    public void startInspection() {
        this.closedForInspection = true;
        System.out.println("Toilet at " + location + " is now closed for inspection.");
    }

    @Override
    public void completeInspection(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("Inspection outcome cannot be empty.");
        }
        this.lastOutcome = outcome.trim();
        this.closedForInspection = false;
        System.out.println("Toilet at " + location + " finished inspection (" + lastOutcome + ") and is open again.");
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    @Override
    public String getInspectionStatus() {
        String state = closedForInspection ? "Closed" : "Open";
        return "Toilet [" + location + "] - Status: " + state + ", Last result: " + lastOutcome;
    }

    @Override
    public String toString() {
        return getInspectionStatus();
    }
}