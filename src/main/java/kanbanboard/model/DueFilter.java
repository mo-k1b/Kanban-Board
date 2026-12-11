package kanbanboard.model;

import java.time.LocalDate;

public enum DueFilter {
    ANY, OVERDUE, TODAY, NEXT_7_DAYS;

    public boolean matches(LocalDate dueDate) {
        return matches(dueDate, LocalDate.now());
    }

    public boolean matches(LocalDate dueDate, LocalDate today) {
        if (this == ANY) {
            return true;
        }
        if (dueDate == null) {
            return false;
        }
        return switch (this) {
            case OVERDUE -> dueDate.isBefore(today);
            case TODAY -> dueDate.isEqual(today);
            case NEXT_7_DAYS -> !dueDate.isBefore(today) && !dueDate.isAfter(today.plusDays(7));
            case ANY -> true;
        };
    }
}