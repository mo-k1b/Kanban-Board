package kanbanboard.model;

public enum PriorityFilter {
    ALL, LOW, MEDIUM, HIGH;

    public boolean matches(Priority priority) {
        return this == ALL || (priority != null && priority.name().equals(name()));
    }
}