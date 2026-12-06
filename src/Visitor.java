package src;

/**
 * Represents a theme park visitor. Ordered naturally by age.
 *
 * @author Shiyuan Yang
 */
public class Visitor extends Person implements Comparable<Visitor> {
    private static final String DEFAULT_TICKET = "Standard";

    private String ticketType;

    /**
     * Creates a Visitor with a default Standard ticket.
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET);
    }

    /**
     * Creates a Visitor with a chosen ticket type.
     *
     * @param id         visitor ID
     * @param name       visitor name
     * @param age        visitor age
     * @param ticketType ticket type such as Standard or VIP
     */
    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type cannot be empty.");
        }
        this.ticketType = ticketType.trim();
    }

    public String getTicketType() {
        return ticketType;
    }

    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare to a null visitor.");
        }
        return Integer.compare(this.getAge(), other.getAge());
    }

    @Override
    public String toString() {
        return "Visitor [" + super.toString() + ", Ticket: " + ticketType + "]";
    }
}