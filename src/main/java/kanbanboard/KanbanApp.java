package kanbanboard;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import kanbanboard.model.CardData;
import kanbanboard.storage.BoardStorage;
import kanbanboard.view.BoardController;
import kanbanboard.view.ViewUtils;

import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Entry point. Loads the saved board, builds the window, and saves the board after every change.
 */
public class KanbanApp extends Application {

    private ResourceBundle bundle;
    private BoardStorage storage;
    private BoardController controller;

    // Waits half a second after the last change, so a burst of changes (like one drag) is saved once.
    private final PauseTransition saveDelay = new PauseTransition(Duration.millis(500));

    // So a problem that repeats (for example a full disk) shows only ONE error dialog.
    private boolean saveErrorShown;

    // True while the "unexpected error" dialog is open, so errors do not pile up dialogs.
    private boolean showingUnexpectedError;

    @Override
    public void start(Stage stage) throws IOException {
        // All user-facing text comes from resources/kanbanboard/messages.properties
        bundle = ResourceBundle.getBundle("kanbanboard.messages");

        // Any exception that nobody handles ends up here: a friendly dialog instead of a stack trace.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                Platform.runLater(() -> showUnexpectedError(error)));

        storage = new BoardStorage(BoardStorage.defaultFile());
        List<List<CardData>> saved = loadSavedBoard(); // null on the first start or after a damaged file

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kanbanboard/board.fxml"), bundle);
        Parent root = loader.load();
        controller = loader.getController();
        controller.loadBoard(saved); // the saved cards, or the sample cards when there is nothing saved

        stage.setTitle(bundle.getString("app.title"));
        stage.setScene(new Scene(root, 1100, 700));
        stage.setMinWidth(800);
        stage.setMinHeight(500);

        // From now on every change of the board is saved shortly afterwards.
        saveDelay.setOnFinished(event -> save());
        controller.setOnBoardChanged(saveDelay::playFromStart);

        stage.show();
    }

    // JavaFX calls this when the program ends: the last chance to save.
    @Override
    public void stop() {
        if (controller == null) {
            return; // the window was never built, so there is nothing to save
        }
        saveDelay.stop();
        try {
            storage.save(controller.snapshot());
        } catch (IOException e) {
            System.err.println("Could not save the board: " + e.getMessage());
        }
    }

    private void save() {
        try {
            storage.save(controller.snapshot());
            saveErrorShown = false;
        } catch (IOException e) {
            if (!saveErrorShown) {
                saveErrorShown = true;
                // runLater: a dialog that waits cannot be opened while an animation (the delay) is running.
                Platform.runLater(() ->
                        ViewUtils.showError(bundle, bundle.getString("alert.error.save"), e.getMessage()));
            }
        }
    }

    // Reads the saved file. A damaged file is kept under another name and the program starts with samples.
    private List<List<CardData>> loadSavedBoard() {
        try {
            return storage.load();
        } catch (IOException e) {
            try {
                storage.moveAside();
            } catch (IOException ignored) {
                // nothing more we can do
            }
            ViewUtils.showError(bundle, bundle.getString("alert.error.load"), e.getMessage());
            return null;
        }
    }

    private void showUnexpectedError(Throwable error) {
        System.err.println("Unexpected error: " + error); // one short line, no stack trace
        if (showingUnexpectedError) {
            return; // another error while the dialog is open: do not open a second dialog
        }
        showingUnexpectedError = true;
        try {
            String details = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            ViewUtils.showError(bundle, bundle.getString("alert.error.unexpected"), details);
        } finally {
            showingUnexpectedError = false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
