package kanbanboard.view;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.model.Priority;
import java.util.ResourceBundle;
import javafx.scene.control.DateCell;
import java.time.LocalDate;


public class EditorController {


    @FXML private TextField titleField;
    @FXML private DatePicker dueDatePicker;
    @FXML private ComboBox<Priority> priorityBox;
    @FXML private TextField assigneeField;
    @FXML private TextArea descriptionArea;
    @FXML private ResourceBundle resources;

    // true while every field is valid; the dialog binds its Save button to this.
    private final BooleanProperty valid = new SimpleBooleanProperty(false);

    @FXML
    private void initialize() {
        priorityBox.getItems().addAll(Priority.values());
        priorityBox.setConverter(ViewUtils.enumConverter(resources, "priority."));
        priorityBox.setValue(Priority.MEDIUM);

        titleField.textProperty().addListener(observable -> validate());
        dueDatePicker.valueProperty().addListener(observable -> validate());
        configureDatePicker();

        validate();
    }

    // Fills the fields with the values of an existing card (editing)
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

    private void configureDatePicker() {
        LocalDate minDate = LocalDate.of(2000, 1, 1);
        LocalDate maxDate = LocalDate.of(2100, 12, 31);

        dueDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                setDisable(empty || date.isBefore(minDate)
                        || date.isAfter(maxDate));
            }
        });
    }
    public void focusFirstField() {
        titleField.requestFocus();
    }

    public BooleanProperty validProperty() {
        return valid;
    }

    // validation

    private void validate() {
        valid.set(!titleField.getText().isBlank() && dueDatePicker.getValue() != null);
    }

}