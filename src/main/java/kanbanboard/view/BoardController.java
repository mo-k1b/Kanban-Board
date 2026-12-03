package kanbanboard.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import kanbanboard.model.Card;
import kanbanboard.model.CardData;
import kanbanboard.viewmodel.BoardViewModel;

import java.io.IOException;
import java.util.Optional;
import java.util.ResourceBundle;

public class BoardController {

    @FXML private ListView<Card> todoList;
    @FXML private ListView<Card> inProgressList;
    @FXML private ListView<Card> reviewList;
    @FXML private ListView<Card> doneList;

    @FXML private MenuItem undoItem;
    @FXML private MenuItem redoItem;

    // JavaFX fills this automatically with the bundle given to the FXMLLoader.
    @FXML private ResourceBundle resources;

    private final BoardViewModel viewModel = new BoardViewModel();

    @FXML
    private void initialize() {
        viewModel.loadSampleData();

        setupColumn(todoList, 0);
        setupColumn(inProgressList, 1);
        setupColumn(reviewList, 2);
        setupColumn(doneList, 3);

        setupUndoMenu();
    }

    // Connects one ListView to its list of cards, its cell design and the Delete key.
    private void setupColumn(ListView<Card> list, int columnIndex) {
        list.setItems(viewModel.getColumn(columnIndex));
        list.setCellFactory(listView -> createCell(columnIndex));

        list.setOnKeyPressed(event -> {
            Card selected = list.getSelectionModel().getSelectedItem();
            if (event.getCode() == KeyCode.DELETE && selected != null) {
                viewModel.deleteCard(columnIndex, selected);
            }
        });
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

    // One card row: double-click edits, right-click offers Edit and Delete.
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
        return cell;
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

            // Save stays disabled while any field is invalid.
            dialog.getDialogPane().lookupButton(saveType).disableProperty().bind(editor.validProperty().not());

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