package kanbanboard.view;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.model.DueFilter;
import kanbanboard.model.PriorityFilter;
import kanbanboard.viewmodel.BoardViewModel;
import javafx.collections.ListChangeListener;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.scene.control.Button;

public class BoardController {

    // The state of a column while a card is dragged over it (the CSS tints the column).
    private static final PseudoClass DROP_COLUMN = PseudoClass.getPseudoClass("drop-column");

    @FXML private ListView<Card> todoList;
    @FXML private ListView<Card> inProgressList;
    @FXML private ListView<Card> reviewList;
    @FXML private ListView<Card> doneList;

    @FXML private TextField searchField;
    @FXML private ComboBox<PriorityFilter> priorityFilterBox;
    @FXML private ComboBox<DueFilter> dueFilterBox;

    @FXML private MenuItem undoItem;
    @FXML private MenuItem redoItem;

    // JavaFX fills this automatically with the bundle given to the FXMLLoader.
    @FXML private ResourceBundle resources;

    private final BoardViewModel viewModel = new BoardViewModel();

    // All four lists together, so we can clear every column highlight in one loop.
    private List<ListView<Card>> lists;

    // The card being dragged and the column it comes from.
    // The drag never leaves our window, so we simply remember the card here.
    private Card draggedCard;
    private int draggedFromColumn;

    @FXML
    private void initialize() {
        lists = List.of(todoList, inProgressList, reviewList, doneList);

        setupColumn(todoList, 0);
        setupColumn(inProgressList, 1);
        setupColumn(reviewList, 2);
        setupColumn(doneList, 3);

        setupFilterBar();
        setupUndoMenu();
    }

    // Called once by KanbanApp after the window is built: the saved cards,
    // or the sample cards on the very first start (saved == null).
    public void loadBoard(List<List<CardData>> saved) {
        if (saved == null) {
            viewModel.loadSampleData();
        } else {
            viewModel.loadColumns(saved);
        }
    }

    // The cards of all columns as plain data, for saving.
    public List<List<CardData>> snapshot() {
        return viewModel.snapshot();
    }

    // KanbanApp gives us an action to run after every change of the board (it triggers the save).
    public void setOnBoardChanged(Runnable action) {
        for (int i = 0; i < BoardViewModel.COLUMN_COUNT; i++) {
            viewModel.getColumn(i).addListener((ListChangeListener<Card>) change -> action.run());
        }
    }

    // Connects one ListView to the VISIBLE (filtered) list of its column, its cell design,
    // the Delete key and drops.
    private void setupColumn(ListView<Card> list, int columnIndex) {
        list.setItems(viewModel.getVisibleColumn(columnIndex));
        list.setCellFactory(listView -> createCell(columnIndex));

        list.setOnKeyPressed(event -> {
            Card selected = list.getSelectionModel().getSelectedItem();
            if (event.getCode() == KeyCode.DELETE && selected != null) {
                viewModel.deleteCard(columnIndex, selected);
            }
        });

        // Dropping on the empty part of a column, or on an empty column, puts the card at the end.
        list.setOnDragOver(event -> {
            if (draggedCard != null) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        list.setOnDragDropped(event -> finishDrop(columnIndex, null, false, event));

        // The column under the dragged card gets tinted.
        list.setOnDragEntered(event -> {
            if (draggedCard != null) {
                highlightColumn(list, true);
            }
        });
        list.setOnDragExited(event -> highlightColumn(list, false));
    }

    // Fills the two drop-downs and connects the three filter controls to the ViewModel.
    private void setupFilterBar() {
        priorityFilterBox.getItems().addAll(PriorityFilter.values());
        priorityFilterBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(PriorityFilter filter) {
                return filter == null ? "" : resources.getString("filter.priority." + filter.name().toLowerCase());
            }

            @Override
            public PriorityFilter fromString(String text) {
                return null; // never needed: the box is not editable
            }
        });
        priorityFilterBox.setValue(PriorityFilter.ALL);

        dueFilterBox.getItems().addAll(DueFilter.values());
        dueFilterBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(DueFilter filter) {
                return filter == null ? "" : resources.getString("filter.due." + filter.name().toLowerCase());
            }

            @Override
            public DueFilter fromString(String text) {
                return null; // never needed: the box is not editable
            }
        });
        dueFilterBox.setValue(DueFilter.ANY);

        // From now on the ViewModel follows the three controls (and filters the lists).
        viewModel.keywordProperty().bind(searchField.textProperty());
        viewModel.priorityFilterProperty().bind(priorityFilterBox.valueProperty());
        viewModel.dueFilterProperty().bind(dueFilterBox.valueProperty());
    }

    // Called by the "Clear filters" button in board.fxml.
    @FXML
    private void handleClearFilters() {
        searchField.clear();
        priorityFilterBox.setValue(PriorityFilter.ALL);
        dueFilterBox.setValue(DueFilter.ANY);
    }

    // Gives the Undo and Redo menu items their keyboard shortcuts (Ctrl+Z, Ctrl+Y)
    // and disables them while there is nothing to undo or redo.
    private void setupUndoMenu() {
        undoItem.setAccelerator(new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN));
        redoItem.setAccelerator(new KeyCodeCombination(KeyCode.Y, KeyCombination.SHORTCUT_DOWN));

        undoItem.disableProperty().bind(viewModel.canUndoProperty().not());
        redoItem.disableProperty().bind(viewModel.canRedoProperty().not());
    }

    @FXML
    private void handleUndo() {
        viewModel.undo();
    }

    @FXML
    private void handleRedo() {
        viewModel.redo();
    }

    // One card row: double-click edits, right-click offers Edit and Delete, and it can be dragged.
    private CardCell createCell(int columnIndex) {
        CardCell cell = new CardCell(resources);

        cell.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2 && !cell.isEmpty()) {
                editCard(cell.getItem());
            }
        });

        MenuItem editItem = new MenuItem(resources.getString("menu.edit"));
        editItem.setOnAction(event -> editCard(cell.getItem()));

        MenuItem deleteItem = new MenuItem(resources.getString("menu.delete"));
        deleteItem.setOnAction(event -> viewModel.deleteCard(columnIndex, cell.getItem()));

        // Empty rows below the last card have nothing to edit or delete.
        editItem.disableProperty().bind(cell.emptyProperty());
        deleteItem.disableProperty().bind(cell.emptyProperty());

        cell.setContextMenu(new ContextMenu(editItem, deleteItem));

        // ---- drag and drop ----

        // 1. Start dragging this card.
        cell.setOnDragDetected(event -> {
            if (cell.isEmpty()) {
                return;
            }
            Dragboard dragboard = cell.startDragAndDrop(TransferMode.MOVE);

            // A drag needs some content. The card itself is remembered in draggedCard.
            ClipboardContent content = new ClipboardContent();
            content.putString(cell.getItem().getTitle());
            dragboard.setContent(content);

            // The picture that follows the mouse: a snapshot of the card.
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);
            dragboard.setDragView(cell.snapshot(parameters, null));

            draggedCard = cell.getItem();
            draggedFromColumn = columnIndex;
            event.consume();
        });

        // 2. While the mouse is over a card: show a line above or below it.
        //    Empty rows are not handled here, so the list below handles them (end of column).
        cell.setOnDragOver(event -> {
            if (draggedCard == null || cell.isEmpty()) {
                return;
            }
            event.acceptTransferModes(TransferMode.MOVE);
            cell.showDropLine(isUpperHalf(cell, event));
            event.consume();
        });
        cell.setOnDragExited(event -> cell.clearDropLine());

        // 3. Drop on a card: before it (upper half) or after it (lower half).
        cell.setOnDragDropped(event -> {
            if (draggedCard == null || cell.isEmpty()) {
                return;
            }
            finishDrop(columnIndex, cell.getItem(), !isUpperHalf(cell, event), event);
        });

        // 4. The drag is over (dropped or cancelled): forget everything about it.
        cell.setOnDragDone(event -> {
            draggedCard = null;
            clearHighlights();
            event.consume();
        });

        return cell;
    }

    private boolean isUpperHalf(CardCell cell, DragEvent event) {
        return event.getY() < cell.getHeight() / 2;
    }

    // Carries out the drop: the ViewModel moves the card (and remembers it for undo).
    private void finishDrop(int columnIndex, Card target, boolean after, DragEvent event) {
        boolean moved = draggedCard != null;
        if (moved) {
            viewModel.moveCard(draggedFromColumn, draggedCard, columnIndex, target, after);
        }
        draggedCard = null;
        clearHighlights();
        event.setDropCompleted(moved);
        event.consume();
    }

    private void highlightColumn(ListView<Card> list, boolean on) {
        // The parent of the list is the grey column box (see board.fxml).
        list.getParent().pseudoClassStateChanged(DROP_COLUMN, on);
    }

    private void clearHighlights() {
        for (ListView<Card> list : lists) {
            highlightColumn(list, false);
        }
    }

    // Called by the "New Card" button in board.fxml.
    @FXML
    private void handleNewCard() {
        showEditor(null).ifPresent(data -> viewModel.addCard(0, data));
    }

    private void editCard(Card card) {
        showEditor(card).ifPresent(data -> viewModel.updateCard(card, data));
    }

    // Opens the editor dialog. Returns the entered values, or nothing if the user cancelled.
    private Optional<CardData> showEditor(Card existing) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kanbanboard/editor.fxml"), resources);
            Parent content = loader.load();
            EditorController editor = loader.getController();
            editor.setCard(existing);

            ButtonType saveType = new ButtonType(resources.getString("button.save"), ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelType = new ButtonType(resources.getString("button.cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.initOwner(todoList.getScene().getWindow());
            dialog.setTitle(resources.getString(existing == null ? "editor.title.new" : "editor.title.edit"));
            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().getButtonTypes().addAll(saveType, cancelType);
            dialog.getDialogPane().getStylesheets().add(
                    getClass().getResource("/kanbanboard/kanban.css").toExternalForm());

            // Save is the default button: pressing Enter in a text field saves the card.
            Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
            saveButton.setDefaultButton(true);

            // Save stays disabled while any field is invalid.
            saveButton.disableProperty().bind(editor.validProperty().not());

            // When the dialog appears, the cursor goes into the first field (the title).
            dialog.setOnShown(event -> Platform.runLater(editor::focusFirstField));

            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isPresent() && result.get() == saveType) {
                return Optional.of(editor.getData());
            }
            return Optional.empty();
        } catch (IOException e) {
            showError(resources.getString("alert.error.editor"));
            return Optional.empty();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(resources.getString("alert.error.title"));
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}