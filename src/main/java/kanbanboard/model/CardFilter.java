package kanbanboard.model;

/**
 * The three filter settings together. matches() says whether a card should be visible.
 */
public record CardFilter(String keyword, PriorityFilter priority, DueFilter due) {

    public boolean matches(Card card) {
        return matchesKeyword(card)
                && priority.matches(card.getPriority())
                && due.matches(card.getDueDate());
    }

    // The keyword is searched in the title, the description and the assignee, ignoring upper/lower case.
    private boolean matchesKeyword(Card card) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String text = keyword.trim().toLowerCase();
        return contains(card.getTitle(), text)
                || contains(card.getDescription(), text)
                || contains(card.getAssignee(), text);
    }

    private static boolean contains(String value, String text) {
        return value != null && value.toLowerCase().contains(text);
    }
}