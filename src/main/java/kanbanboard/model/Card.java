package kanbanboard.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Card {

    private final StringProperty title = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final StringProperty assignee = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dueDate = new SimpleObjectProperty<>();
    private final ObjectProperty<Priority> priority = new SimpleObjectProperty<>(Priority.MEDIUM);

    public Card(String title, String description, String assignee, LocalDate dueDate, Priority priority) {
        this.title.set(title);
        this.description.set(description);
        this.assignee.set(assignee);
        this.dueDate.set(dueDate);
        this.priority.set(priority);
    }

    public String getTitle() { return title.get(); }
    public void setTitle(String value) { title.set(value); }
    public StringProperty titleProperty() { return title; }

    public String getDescription() { return description.get(); }
    public void setDescription(String value) { description.set(value); }
    public StringProperty descriptionProperty() { return description; }

    public String getAssignee() { return assignee.get(); }
    public void setAssignee(String value) { assignee.set(value); }
    public StringProperty assigneeProperty() { return assignee; }

    public LocalDate getDueDate() { return dueDate.get(); }
    public void setDueDate(LocalDate value) { dueDate.set(value); }
    public ObjectProperty<LocalDate> dueDateProperty() { return dueDate; }

    public Priority getPriority() { return priority.get(); }
    public void setPriority(Priority value) { priority.set(value); }
    public ObjectProperty<Priority> priorityProperty() { return priority; }

    // Copies all five values of a CardData into this card (used by edit and by undo).
    public void apply(CardData data) {
        setTitle(data.title());
        setDescription(data.description());
        setAssignee(data.assignee());
        setDueDate(data.dueDate());
        setPriority(data.priority());
    }

    // The cards are drawn by CardCell; toString() just gives a readable name (handy for debugging).
    @Override
    public String toString() {
        return getTitle();
    }
}