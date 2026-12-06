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

    @Override
    public String toString() {
        return "Staff [" + super.toString() + ", Role: " + role + "]";
    }
}