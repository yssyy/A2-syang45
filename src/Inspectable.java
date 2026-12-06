package src;

/**
 * Interface for park items that need safety inspections.
 *
 * @author Shiyuan Yang
 */
public interface Inspectable {
    void startInspection();
    void completeInspection(String outcome);
    boolean isClosedForInspection();
    String getInspectionStatus();
}