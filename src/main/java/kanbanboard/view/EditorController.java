package kanbanboard.view;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.model.Priority;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controller of editor.fxml: fills the fields, validates them on every change,
 * and hands the entered values back as a CardData.
 */
public class EditorController {

    private static final int MAX_TITLE = 60;
    private static final int MAX_ASSIGNEE = 40;
    private static final int MAX_DESCRIPTION = 300;

    @FXML private TextField titleField;
    @FXML private Label titleError;
    @FXML private DatePicker dueDatePicker;
    @FXML private Label dueDateError;
    @FXML private ComboBox<Priority> priorityBox;
    @FXML private TextField assigneeField;
    @FXML private Label assigneeError;
    @FXML private TextArea descriptionArea;
    @FXML private Label descriptionError;
    @FXML private ResourceBundle resources;

    // true while every field is valid; the dialog binds its Save button to this.
    private final BooleanProperty valid = new SimpleBooleanProperty(false);

    @FXML
    private void initialize() {
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Priority priority) {
                return priority == null ? "" : resources.getString("priority." + priority.name().toLowerCase());
            }

            @Override
            public Priority fromString(String text) {
                return null; // never needed: the box is not editable
            }
        });
        priorityBox.setValue(Priority.MEDIUM);

        // Validate again whenever any field changes.
        titleField.textProperty().addListener(observable -> validate());
        dueDatePicker.valueProperty().addListener(observable -> validate());
        assigneeField.textProperty().addListener(observable -> validate());
        descriptionArea.textProperty().addListener(observable -> validate());

        validate();
    }

    // Fills the fields with the values of an existing card (editing). For a new card, do not call it.
    public void setCard(Card card) {
        if (card == null) {
            return;
        }
        titleField.setText(card.getTitle());
        dueDatePicker.setValue(card.getDueDate());
        priorityBox.setValue(card.getPriority());
        assigneeField.setText(card.getAssignee());
        descriptionArea.setText(card.getDescription());
    }

    public CardData getData() {
        return new CardData(
                titleField.getText().trim(),
                descriptionArea.getText().trim(),
                assigneeField.getText().trim(),
                dueDatePicker.getValue(),
                priorityBox.getValue());
    }

    // Puts the cursor into the first field (the title), so the user can start typing at once.
    public void focusFirstField() {
        titleField.requestFocus();
    }

    public BooleanProperty validProperty() {

        return valid;
    }

    // ---------------------------------------------------------------- validation

    private void validate() {
        boolean ok = true;
        // "&=" (not "&&") so that EVERY field is checked and shows its message.
        ok &= show(titleField, titleError, titleProblem());
        ok &= show(dueDatePicker, dueDateError, dueDateProblem());
        ok &= show(assigneeField, assigneeError, assigneeProblem());
        ok &= show(descriptionArea, descriptionError, descriptionProblem());
        valid.set(ok);
    }

    // Shows the problem (or clears it) for one field. Returns true when the field is fine.
    private boolean show(Control field, Label errorLabel, String problem) {
        field.getStyleClass().remove("invalid");
        if (problem == null) {
            errorLabel.setText("");
            return true;
        }
        field.getStyleClass().add("invalid");
        errorLabel.setText(problem);
        return false;
    }

    private String titleProblem() {
        String text = titleField.getText().trim();
        if (text.isEmpty()) {
            return resources.getString("error.required.title");
        }
        if (text.length() > MAX_TITLE) {
            return String.format(resources.getString("error.too.long"), MAX_TITLE);
        }
        return null;
    }

    private String dueDateProblem() {
        LocalDate date = dueDatePicker.getValue();
        if (date == null) {
            return resources.getString("error.required.duedate");
        }
        if (date.getYear() < 2000 || date.getYear() > 2100) {
            return resources.getString("error.duedate.range");
        }
        return null;
    }

    private String assigneeProblem() {
        if (assigneeField.getText().trim().length() > MAX_ASSIGNEE) {
            return String.format(resources.getString("error.too.long"), MAX_ASSIGNEE);
        }
        return null;
    }

    private String descriptionProblem() {
        if (descriptionArea.getText().trim().length() > MAX_DESCRIPTION) {
            return String.format(resources.getString("error.too.long"), MAX_DESCRIPTION);
        }
        return null;
    }
}