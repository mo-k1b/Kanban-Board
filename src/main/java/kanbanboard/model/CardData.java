package kanbanboard.model;

import java.time.LocalDate;

/**
 * The five editable values of a card, bundled together.
 * The editor dialog returns one of these; the ViewModel applies it to a card.
 */
public record CardData(String title, String description, String assignee, LocalDate dueDate, Priority priority) {

    // Copies the current values of a card (used for undo and for saving).
    public static CardData of(Card card) {
        return new CardData(card.getTitle(), card.getDescription(), card.getAssignee(),
                card.getDueDate(), card.getPriority());
    }
}