package kanbanboard.undo;

import javafx.collections.ObservableList;
import kanbanboard.model.Card;

/**
 * Removes a card from its column. Remembers the position so undo puts it back in the same place.
 */
public class DeleteCardCommand implements Command {

    private final ObservableList<Card> column;
    private final Card card;
    private int index;

    public DeleteCardCommand(ObservableList<Card> column, Card card) {
        this.column = column;
        this.card = card;
    }

    @Override
    public void execute() {
        index = column.indexOf(card);
        column.remove(card);
    }

    @Override
    public void undo() {
        column.add(index, card);
    }
}