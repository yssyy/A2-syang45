package src;

/**
 * Represents a ride attraction that requires inspection and only runs if someone is waiting.
 *
 * @author Shiyuan Yang
 */
public class Ride extends Attraction implements Inspectable {
    private int minHeightCm;
    private boolean closedForInspection;
    private String lastOutcome;

    /**
     * Creates a Ride with a minimum height limit.
     *
     * @param attractionId        unique ride ID
     * @param name                ride name
     * @param maxVisitorsPerCycle max riders per cycle
     * @param minHeightCm         minimum height in centimetres
     */
    public Ride(String attractionId, String name, int maxVisitorsPerCycle, int minHeightCm) {
        super(attractionId, name, maxVisitorsPerCycle);
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("Minimum height cannot be negative.");
        }
        this.minHeightCm = minHeightCm;
        this.closedForInspection = false;
        this.lastOutcome = "Not inspected yet";
    }

    public int getMinHeightCm() {
        return minHeightCm;
    }

    @Override
    public void startInspection() {
        this.closedForInspection = true;
        System.out.println("Ride " + getName() + " is now closed for safety inspection.");
    }

    @Override
    public void completeInspection(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("Inspection outcome cannot be empty.");
        }
        this.lastOutcome = outcome.trim();
        this.closedForInspection = false;
        System.out.println("Ride " + getName() + " finished inspection (" + lastOutcome + ") and is open again.");
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    @Override
    public String getInspectionStatus() {
        String state = closedForInspection ? "Closed" : "Open";
        return "Ride [" + getName() + "] - Status: " + state + ", Last result: " + lastOutcome;
    }

    @Override
    public int runOneCycle() {
        if (getOperator() == null) {
            System.out.println("Ride " + getName() + " cannot run: no operator assigned.");
            return 0;
        }
        if (closedForInspection) {
            System.out.println("Ride " + getName() + " cannot run: closed for inspection.");
            return 0;
        }
        if (!hasWaitingVisitors()) {
            System.out.println("Ride " + getName() + " cannot run: waiting line is empty.");
            return 0;
        }

        int served = 0;
        while (served < getMaxVisitorsPerCycle() && hasWaitingVisitors()) {
            Visitor v = pollNextVisitor();
            if (v != null) {
                addVisitorToHistory(v);
                served++;
            }
        }
        incrementCycles();
        System.out.println("Ride " + getName() + " completed cycle " + getNumOfCycles()
                + ", served " + served + " visitor(s).");
        return served;
    }

    @Override
    public String toString() {
        return "Ride [" + super.toString() + ", MinHeight: " + minHeightCm + "cm]";
    }
}