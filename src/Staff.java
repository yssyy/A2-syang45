package src;

/**
 * Represents a staff member who operates or inspects park facilities.
 *
 * @author Shiyuan Yang
 */
public class Staff extends Person {
    private static final String DEFAULT_ROLE = "Ride Operator";

    private String role;

    /**
     * Creates a Staff member with the default role.
     */
    public Staff(int id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /**
     * Creates a Staff member with a specific role.
     *
     * @param id   staff ID
     * @param name staff name
     * @param age  staff age
     * @param role job title in the park
     */
    public Staff(int id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be empty.");
        }
        this.role = role.trim();
    }

    public String getRole() {
        return role;
    }

    /**
     * Inspects any Inspectable item, showing it is closed while being checked.
     *
     * @param item    the item to inspect (such as a Ride or Toilet)
     * @param outcome the inspection result
     */
    public void performInspection(Inspectable item, String outcome) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot inspect a null item.");
        }
        System.out.println("Staff " + getName() + " started inspecting...");
        item.startInspection();
        System.out.println("During inspection -> " + item.getInspectionStatus());
        item.completeInspection(outcome);
    }

    @Override
    public String toString() {
        return "Staff [" + super.toString() + ", Role: " + role + "]";
    }
}