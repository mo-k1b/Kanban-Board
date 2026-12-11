package kanbanboard.model;

import java.time.LocalDate;


public record CardData(String title, String description, String assignee, LocalDate dueDate, Priority priority) {

    public static CardData of(Card card) {
        return new CardData(card.getTitle(), card.getDescription(), card.getAssignee(),
                card.getDueDate(), card.getPriority());
    }
}