package kanbanboard.model;

import java.time.LocalDate;

/**
 * The choices of the "due date" filter. ANY means "no filter".
 */
public enum DueFilter {
    ANY, OVERDUE, TODAY, NEXT_7_DAYS;

    public boolean matches(LocalDate dueDate) {
        return matches(dueDate, LocalDate.now());
    }

    // "today" is a parameter so the rule can be checked with a fixed date.
    public boolean matches(LocalDate dueDate, LocalDate today) {
        if (this == ANY) {
            return true;
        }
        if (dueDate == null) {
            return false; // a card without a due date is never overdue, due today, or due soon
        }
        return switch (this) {
            case OVERDUE -> dueDate.isBefore(today);
            case TODAY -> dueDate.isEqual(today);
            case NEXT_7_DAYS -> !dueDate.isBefore(today) && !dueDate.isAfter(today.plusDays(7));
            case ANY -> true;
        };
    }
}