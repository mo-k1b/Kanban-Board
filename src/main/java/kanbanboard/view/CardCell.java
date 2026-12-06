package kanbanboard.view;

import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import kanbanboard.model.Card;

import java.util.ResourceBundle;

public class CardCell extends ListCell<Card> {

    // Two "states" a card can be in while another card is dragged over it. The CSS draws the line.
    private static final PseudoClass DROP_ABOVE = PseudoClass.getPseudoClass("drop-above");
    private static final PseudoClass DROP_BELOW = PseudoClass.getPseudoClass("drop-below");

    private final ResourceBundle bundle;

    // The card layout is built ONCE per cell; updateItem only changes the texts.
    private final Label titleLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final Label priorityLabel = new Label();
    private final Label dueLabel = new Label();
    private final Label assigneeLabel = new Label();
    private final HBox infoRow = new HBox(8, priorityLabel, dueLabel, assigneeLabel);
    private final VBox cardBox = new VBox(6, titleLabel, descriptionLabel, infoRow);

    public CardCell(ResourceBundle bundle) {
        this.bundle = bundle;

        cardBox.getStyleClass().add("card-item");
        titleLabel.getStyleClass().add("card-title");
        descriptionLabel.getStyleClass().add("card-description");
        dueLabel.getStyleClass().add("card-subtitle");
        assigneeLabel.getStyleClass().add("card-subtitle");

        titleLabel.setWrapText(true);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        // The card is exactly as wide as the cell. So a long description is cut with "..."
        // instead of stretching the card. The full text is in the editor (double-click the card).
        cardBox.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(0, getWidth() - 2), widthProperty()));

        // Prevents a horizontal scrollbar when the title text wraps.
        setPrefWidth(0);
    }

    // Shows a blue line above or below this card while another card is dragged over it.
    public void showDropLine(boolean above) {
        pseudoClassStateChanged(DROP_ABOVE, above);
        pseudoClassStateChanged(DROP_BELOW, !above);
    }

    public void clearDropLine() {
        pseudoClassStateChanged(DROP_ABOVE, false);
        pseudoClassStateChanged(DROP_BELOW, false);
    }

    @Override
    protected void updateItem(Card item, boolean empty) {
        super.updateItem(item, empty); // always call this first

        // A recycled cell must not keep a drop line from an earlier drag.
        clearDropLine();

        // Empty rows below the last card: show nothing.
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        titleLabel.setText(item.getTitle());

        // The description in ONE line: line breaks and double spaces become a single space.
        // A card without a description gets no description line at all.
        String description = item.getDescription() == null
                ? ""
                : item.getDescription().replaceAll("\\s+", " ").strip();
        descriptionLabel.setText(description);
        descriptionLabel.setVisible(!description.isEmpty());
        descriptionLabel.setManaged(!description.isEmpty());

        String level = item.getPriority().name().toLowerCase(); // "high", "medium" or "low"
        cardBox.getStyleClass().setAll("card-item", "card-" + level);
        priorityLabel.setText(bundle.getString("priority." + level));
        priorityLabel.getStyleClass().setAll("badge", "badge-" + level);

        if (item.getDueDate() == null) {
            dueLabel.setText(bundle.getString("card.nodue"));
        } else {
            dueLabel.setText(String.format(bundle.getString("card.due"), item.getDueDate()));
        }

        String assignee = item.getAssignee();
        if (assignee == null || assignee.isBlank()) {
            assigneeLabel.setText(bundle.getString("card.unassigned"));
        } else {
            assigneeLabel.setText(assignee);
        }

        setText(null);
        setGraphic(cardBox);
    }
}