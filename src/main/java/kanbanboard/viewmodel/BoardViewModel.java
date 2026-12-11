package kanbanboard.viewmodel;

import javafx.beans.Observable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.model.DueFilter;
import kanbanboard.model.Priority;
import kanbanboard.model.PriorityFilter;
import kanbanboard.undo.UndoManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BoardViewModel {

    public static final int COLUMN_COUNT = 4; // To Do, In Progress, Review, Done

    private final List<ObservableList<Card>> columns = new ArrayList<>();
    private final List<FilteredList<Card>> visibleColumns = new ArrayList<>();
    private final UndoManager undoManager = new UndoManager();


    // Runs after every action that changes the cards.
    private Runnable onChanged = () -> { };

    //filter settings
    private final StringProperty keyword = new SimpleStringProperty("");
    private final ObjectProperty<PriorityFilter> priorityFilter = new SimpleObjectProperty<>(PriorityFilter.ALL);
    private final ObjectProperty<DueFilter> dueFilter = new SimpleObjectProperty<>(DueFilter.ANY);



    // The action to run after every change of the cards: add, edit, delete, move, undo and redo.
    public void setOnChanged(Runnable action) {
        onChanged = action;
    }

    public BoardViewModel() {
        for (int i = 0; i < COLUMN_COUNT; i++) {
            // The "extractor": the list also reports a change when a card's property changes.
            ObservableList<Card> full = FXCollections.observableArrayList(card -> new Observable[] {
                    card.titleProperty(),
                    card.descriptionProperty(),
                    card.assigneeProperty(),
                    card.dueDateProperty(),
                    card.priorityProperty()
            });
            columns.add(full);
            visibleColumns.add(new FilteredList<>(full));
        }

        keyword.addListener(observable -> updateFilter());
        priorityFilter.addListener(observable -> updateFilter());
        dueFilter.addListener(observable -> updateFilter());
    }

    private void updateFilter() {
        String text = keyword.get() == null ? "" : keyword.get().trim().toLowerCase();
        PriorityFilter priority = priorityFilter.get();
        DueFilter due = dueFilter.get();
        for (FilteredList<Card> visible : visibleColumns) {
            visible.setPredicate(card -> matchesKeyword(card, text)
                    && priority.matches(card.getPriority())
                    && due.matches(card.getDueDate()));
        }
    }

    private static boolean matchesKeyword(Card card, String text) {
        return text.isEmpty()
                || contains(card.getTitle(), text)
                || contains(card.getDescription(), text)
                || contains(card.getAssignee(), text);
    }

    private static boolean contains(String value, String text) {
        return value != null && value.toLowerCase().contains(text);
    }

    // The full list of a column (the real order).
    public ObservableList<Card> getColumn(int index) {
        return columns.get(index);
    }

    // The filtered view of a column.
    public ObservableList<Card> getVisibleColumn(int index) {
        return visibleColumns.get(index);
    }

    public StringProperty keywordProperty() {
        return keyword;
    }

    public ObjectProperty<PriorityFilter> priorityFilterProperty() {
        return priorityFilter;
    }

    public ObjectProperty<DueFilter> dueFilterProperty() {
        return dueFilter;
    }

    public void addCard(int columnIndex, CardData data) {
        ObservableList<Card> column = columns.get(columnIndex);

        Card card = new Card(data.title(), data.description(), data.assignee(),
                data.dueDate(), data.priority());

        int index = column.size();

        undoManager.run(
                () -> column.add(index, card),
                () -> column.remove(card)
        );

        onChanged.run();
    }

    // Changes an existing card.
    public void updateCard(Card card, CardData data) {
        CardData before = CardData.of(card);
        if (before.equals(data)) {
            return; // nothing changed, so there is nothing to undo
        }
        undoManager.run(() -> card.apply(data), () -> card.apply(before));
        onChanged.run();

    }

    // Removes a card.
    public void deleteCard(int columnIndex, Card card) {
        ObservableList<Card> column = columns.get(columnIndex);
        int index = column.indexOf(card); // undo puts the card back in the same place
        undoManager.run(() -> column.remove(card), () -> column.add(index, card));
        onChanged.run();

    }

    // Moves a card inside its column or to another column.
    // target: the card the dragged card was dropped next to, or null for "the end of the column"
    // after:  true = place it behind the target, false = in front of the target
    // All positions are looked up in the FULL list of the column. So the result is correct even
    public void moveCard(int fromColumn, Card card, int toColumn, Card target, boolean after) {
        if (card == target) {
            return; // dropped on itself
        }
        ObservableList<Card> from = columns.get(fromColumn);
        ObservableList<Card> to = columns.get(toColumn);
        boolean sameColumn = from == to;
        int fromIndex = from.indexOf(card);

        // Where the card is inserted, counted AFTER it has been taken out of its old place.
        int toIndex;
        if (target == null) {
            toIndex = sameColumn ? to.size() - 1 : to.size(); // the end of the column
        } else {
            int targetIndex = to.indexOf(target);
            toIndex = targetIndex + (after ? 1 : 0);
            if (sameColumn && fromIndex < targetIndex) {
                toIndex--; // taking the card out moves everything behind it one place forward
            }
        }

        if (sameColumn && toIndex == fromIndex) {
            return; // the card would stay where it is
        }
        int insertAt = toIndex;
        undoManager.run(
                () -> {
                    from.remove(card);
                    to.add(insertAt, card);
                },
                () -> {
                    to.remove(card);
                    from.add(fromIndex, card);
                });

        onChanged.run();

    }

    public void undo() {
        undoManager.undo();
        onChanged.run();

    }

    public void redo() {
        undoManager.redo();
        onChanged.run();

    }


    public List<List<CardData>> snapshot() {
        List<List<CardData>> result = new ArrayList<>();
        for (ObservableList<Card> column : columns) {
            List<CardData> cards = new ArrayList<>();
            for (Card card : column) {
                cards.add(CardData.of(card));
            }
            result.add(cards);
        }
        return result;
    }

    // Fills the columns with saved cards, in the saved order. Used at start-up.
    public void loadColumns(List<List<CardData>> saved) {
        for (int i = 0; i < Math.min(COLUMN_COUNT, saved.size()); i++) {
            for (CardData data : saved.get(i)) {
                columns.get(i).add(new Card(
                        data.title(),
                        data.description(),
                        data.assignee(),
                        data.dueDate(),
                        data.priority()
                ));
            }
        }
    }

}