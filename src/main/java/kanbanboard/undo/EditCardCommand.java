package kanbanboard.undo;

import kanbanboard.model.Card;
import kanbanboard.model.CardData;

/**
 * Changes the values of a card. Remembers the old and the new values.
 */
public class EditCardCommand implements Command {

    private final Card card;
    private final CardData before;
    private final CardData after;

    public EditCardCommand(Card card, CardData before, CardData after) {
        this.card = card;
        this.before = before;
        this.after = after;
    }

    @Override
    public void execute() {
        card.apply(after);
    }

    @Override
    public void undo() {
        card.apply(before);
    }
}