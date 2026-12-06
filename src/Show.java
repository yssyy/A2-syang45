package src;

/**
 * Represents a live show that runs whenever an operator is assigned, even with an empty queue.
 *
 * @author Shiyuan Yang
 */
public class Show extends Attraction {
    private String venue;

    /**
     * Creates a Show at a given venue.
     *
     * @param attractionId        unique show ID
     * @param name                show name
     * @param maxVisitorsPerCycle max audience size per show
     * @param venue               stage or theatre name
     */
    public Show(String attractionId, String name, int maxVisitorsPerCycle, String venue) {
        super(attractionId, name, maxVisitorsPerCycle);
        if (venue == null || venue.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue cannot be empty.");
        }
        this.venue = venue.trim();
    }

    public String getVenue() {
        return venue;
    }

    @Override
    public int runOneCycle() {
        if (getOperator() == null) {
            System.out.println("Show " + getName() + " cannot run: no operator assigned.");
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
        if (served == 0) {
            System.out.println("Show " + getName() + " completed cycle " + getNumOfCycles()
                    + " to an empty house.");
        } else {
            System.out.println("Show " + getName() + " completed cycle " + getNumOfCycles()
                    + ", served " + served + " visitor(s).");
        }
        return served;
    }

    @Override
    public String toString() {
        return "Show [" + super.toString() + ", Venue: " + venue + "]";
    }
}