package src;

import java.util.Comparator;

/**
 * Compares two visitors by name first, and by ticket type if they share the same name.
 *
 * @author Shiyuan Yang
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor v1, Visitor v2) {
        int nameCheck = v1.getName().compareToIgnoreCase(v2.getName());
        if (nameCheck != 0) {
            return nameCheck;
        }
        return v1.getTicketType().compareToIgnoreCase(v2.getTicketType());
    }
}