package kanbanboard.viewmodel;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.model.Priority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BoardViewModel {

    public static final int COLUMN_COUNT = 4; // To Do, In Progress, Review, Done

    // columns.get(0) is the full list of the "To Do" column, and so on.
    private final List<ObservableList<Card>> columns = new ArrayList<>();

    public BoardViewModel() {
        for (int i = 0; i < COLUMN_COUNT; i++) {
            // The "extractor": the list also reports a change when a card's property changes.
            columns.add(FXCollections.observableArrayList(card -> new Observable[] {
                    card.titleProperty(),
                    card.descriptionProperty(),
                    card.assigneeProperty(),
                    card.dueDateProperty(),
                    card.priorityProperty()
            }));
        }
    }

    public ObservableList<Card> getColumn(int index) {
        return columns.get(index);
    }

    // Adds a new card at the end of a column.
    public void addCard(int columnIndex, CardData data) {
        columns.get(columnIndex).add(new Card(data.title(), data.description(), data.assignee(),
                data.dueDate(), data.priority()));
    }

    // Changes an existing card. The extractor makes the list refresh the card on screen.
    public void updateCard(Card card, CardData data) {
        card.setTitle(data.title());
        card.setDescription(data.description());
        card.setAssignee(data.assignee());
        card.setDueDate(data.dueDate());
        card.setPriority(data.priority());
    }

    public void deleteCard(int columnIndex, Card card) {
        columns.get(columnIndex).remove(card);
    }

    // Temporary sample data. In Phase 7 the real data will come from the JSON file.
    public void loadSampleData() {
        LocalDate today = LocalDate.now();
        columns.get(0).addAll(
                new Card("Design login screen", "Sketch the layout", "Anna", today.plusDays(5), Priority.HIGH),
                new Card("Write project report", "First draft", "Bence", today.plusDays(10), Priority.MEDIUM));
        columns.get(1).addAll(
                new Card("Build task editor", "Dialog with validation", "Csilla", today.plusDays(3), Priority.HIGH));
        columns.get(2).addAll(
                new Card("Review CSS styles", "Colours and spacing", "Dávid", today.plusDays(1), Priority.LOW));
        columns.get(3).addAll(
                new Card("Set up Maven project", "JavaFX 27 and JDK 27", "Anna", today.minusDays(2), Priority.MEDIUM));
    }
}