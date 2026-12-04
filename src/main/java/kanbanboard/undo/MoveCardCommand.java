package kanbanboard.undo;

import javafx.collections.ObservableList;
import kanbanboard.model.Card;

/**
 * Moves a card inside its column or to another column.
 * Remembers the old position so undo puts the card back exactly where it was.
 */
public class MoveCardCommand implements Command {

    private final ObservableList<Card> from;
    private final ObservableList<Card> to;
    private final Card card;
    private final int toIndex; // position in "to" counted AFTER the card has been taken out of "from"
    private int fromIndex;

    public MoveCardCommand(ObservableList<Card> from, ObservableList<Card> to, Card card, int toIndex) {
        this.from = from;
        this.to = to;
        this.card = card;
        this.toIndex = toIndex;
    }

    @Override
    public void execute() {
        fromIndex = from.indexOf(card);
        from.remove(card);
        to.add(toIndex, card);
    }

    @Override
    public void undo() {
        to.remove(card);
        from.add(fromIndex, card);
    }
}