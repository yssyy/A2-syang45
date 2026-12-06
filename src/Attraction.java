package src;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Queue;

/**
 * Abstract base class for theme park attractions.
 * Holds the waiting queue, visit history, operator, and cycle counter.
 *
 * @author Shiyuan Yang
 */
public abstract class Attraction {
    private String attractionId;
    private String name;
    private int maxVisitorsPerCycle;
    private Staff operator;
    private Queue<Visitor> waitingLine;
    private ArrayList<Visitor> visitHistory;
    private int numOfCycles;

    /**
     * Creates an Attraction with a unique ID, name, and cycle capacity.
     *
     * @param attractionId        unique identifier (e.g., R01, S01)
     * @param name                attraction name
     * @param maxVisitorsPerCycle max visitors served in one cycle
     */
    public Attraction(String attractionId, String name, int maxVisitorsPerCycle) {
        if (attractionId == null || attractionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name cannot be empty.");
        }
        if (maxVisitorsPerCycle <= 0) {
            throw new IllegalArgumentException("Max visitors per cycle must be positive.");
        }
        this.attractionId = attractionId.trim();
        this.name = name.trim();
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
        this.operator = null;
        this.waitingLine = new ArrayDeque<Visitor>();
        this.visitHistory = new ArrayList<Visitor>();
        this.numOfCycles = 0;
    }

    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getNumOfCycles() {
        return numOfCycles;
    }

    public ArrayList<Visitor> getVisitHistoryCopy() {
        return new ArrayList<Visitor>(visitHistory);
    }

    public Queue<Visitor> getWaitingLineCopy() {
        return new ArrayDeque<Visitor>(waitingLine);
    }

    protected void incrementCycles() {
        this.numOfCycles++;
    }

    protected boolean hasWaitingVisitors() {
        return !waitingLine.isEmpty();
    }

    protected Visitor pollNextVisitor() {
        return waitingLine.poll();
    }

    // Helper methods for restoring saved state in Part 7 without extra simulation logs
    public void restoreOperator(Staff staff) {
        this.operator = staff;
    }

    public void restoreCycles(int cycles) {
        if (cycles >= 0) {
            this.numOfCycles = cycles;
        }
    }

    public void restoreQueueVisitor(Visitor visitor) {
        if (visitor != null) {
            this.waitingLine.offer(visitor);
        }
    }

    public void restoreHistoryVisitor(Visitor visitor) {
        if (visitor != null) {
            this.visitHistory.add(visitor);
        }
    }

    /**
     * Assigns a staff member to operate this attraction.
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("Cannot assign a null operator to " + name + ".");
            return;
        }
        this.operator = staff;
        System.out.println("Assigned " + staff.getName() + " to operate " + name + ".");
    }

    /**
     * Removes the current operator from this attraction.
     */
    public void removeOperator() {
        if (this.operator == null) {
            System.out.println(name + " has no operator to remove.");
            return;
        }
        System.out.println("Removed operator " + this.operator.getName() + " from " + name + ".");
        this.operator = null;
    }

    // --- Part 3: Waiting line operations (FIFO using ArrayDeque) ---

    public void addVisitorToQueue(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Cannot add a null visitor to " + name + " queue.");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println(visitor.getName() + " joined the waiting line for " + name + ".");
    }

    public Visitor removeVisitorFromQueue() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("The waiting line for " + name + " is empty.");
            return null;
        }
        System.out.println(next.getName() + " was taken from the front of the waiting line for " + name + ".");
        return next;
    }

    public void printQueue() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + " waiting):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        Iterator<Visitor> it = waitingLine.iterator();
        int pos = 1;
        while (it.hasNext()) {
            System.out.println("  " + pos + ". " + it.next());
            pos++;
        }
    }

    // --- Part 4: Visit history operations (ArrayList + Iterator + Sorting) ---

    public void addVisitorToHistory(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Cannot add a null visitor to " + name + " history.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println(visitor.getName() + " added to visit history of " + name + ".");
    }

    public boolean checkVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        System.out.println("Check history for " + visitor.getName() + " on " + name + ": " + found);
        return found;
    }

    public int numberOfVisitors() {
        System.out.println(name + " total visitors served: " + visitHistory.size());
        return visitHistory.size();
    }

    public void printHistory() {
        System.out.println("Visit history for " + name + " (" + visitHistory.size() + " records):");
        if (visitHistory.isEmpty()) {
            System.out.println("  (no visitors yet)");
            return;
        }
        Iterator<Visitor> it = visitHistory.iterator();
        while (it.hasNext()) {
            System.out.println("  - " + it.next());
        }
    }

    public void printHistoryByAge() {
        System.out.println("Visit history for " + name + " (sorted by age):");
        if (visitHistory.isEmpty()) {
            System.out.println("  (no visitors yet)");
            return;
        }
        // Sort a copy so the original serving order stays untouched
        ArrayList<Visitor> copy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(copy);
        Iterator<Visitor> it = copy.iterator();
        while (it.hasNext()) {
            System.out.println("  - " + it.next());
        }
    }

    public void printHistoryByNameAndTicket() {
        System.out.println("Visit history for " + name + " (sorted by name, then ticket type):");
        if (visitHistory.isEmpty()) {
            System.out.println("  (no visitors yet)");
            return;
        }
        ArrayList<Visitor> copy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(copy, new VisitorNameComparator());
        Iterator<Visitor> it = copy.iterator();
        while (it.hasNext()) {
            System.out.println("  - " + it.next());
        }
    }

    /**
     * Runs one operating cycle using the subclass's own rules.
     *
     * @return number of visitors served in this cycle
     */
    public abstract int runOneCycle();

    @Override
    public String toString() {
        String op = (operator != null) ? operator.getName() : "None";
        return "ID: " + attractionId + ", Name: " + name
                + ", Capacity: " + maxVisitorsPerCycle
                + ", Operator: " + op
                + ", Cycles: " + numOfCycles;
    }
}