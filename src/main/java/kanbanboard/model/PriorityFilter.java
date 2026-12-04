package kanbanboard.model;

/**
 * The choices of the "priority" filter. ALL means "no filter".
 */
public enum PriorityFilter {
    ALL, LOW, MEDIUM, HIGH;

    public boolean matches(Priority priority) {
        return this == ALL || (priority != null && priority.name().equals(name()));
    }
}