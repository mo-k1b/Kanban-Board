package kanbanboard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Screen;
import javafx.stage.Stage;
import kanbanboard.storage.AutoSaver;
import kanbanboard.storage.BoardStorage;
import kanbanboard.storage.SavedState;
import kanbanboard.storage.WindowSettings;
import kanbanboard.view.BoardController;

import java.io.IOException;
import javafx.application.Platform;
import java.util.ResourceBundle;

/**
 * Entry point. Loads the saved board, builds the window, and saves everything again when it closes.
 */
public class KanbanApp extends Application {

    private static final double DEFAULT_WIDTH = 1100;
    private static final double DEFAULT_HEIGHT = 700;
    private static final double MIN_WIDTH = 800;
    private static final double MIN_HEIGHT = 500;

    private Stage stage;
    private ResourceBundle bundle;
    private AutoSaver autoSaver;
    // True while the "unexpected error" dialog is open, so errors do not pile up dialogs.
    private boolean showingUnexpectedError;

    // The last known position and size of the window while it was NOT maximized (null if unknown).
    private WindowSettings lastNormalWindow;

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;

        // All user-facing text comes from resources/kanbanboard/messages.properties
        bundle = ResourceBundle.getBundle("kanbanboard.messages");

        // Any exception that nobody handles ends up here: a friendly dialog instead of a stack trace.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                Platform.runLater(() -> showUnexpectedError(error)));

        BoardStorage storage = new BoardStorage(BoardStorage.defaultFile());
        SavedState saved = loadSavedState(storage); // null on the first start or after a damaged file

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kanbanboard/board.fxml"), bundle);
        Parent root = loader.load();
        BoardController controller = loader.getController();

        // The saved cards, or the sample cards when there is nothing saved.
        controller.loadBoard(saved == null ? null : saved.columns());

        stage.setTitle(bundle.getString("app.title"));
        stage.setScene(new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT));
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);

        lastNormalWindow = saved == null ? null : saved.window();
        restoreWindow(lastNormalWindow);

        // From now on every change of the board is saved in the background.
        autoSaver = new AutoSaver(storage,
                () -> new SavedState(controller.snapshot(), currentWindow()),
                message -> showError(bundle.getString("alert.error.save"), message));
        controller.setOnBoardChanged(autoSaver::requestSave);

        stage.show();
    }

    // JavaFX calls this when the program ends: the last chance to save and to clean up.
    @Override
    public void stop() {
        if (autoSaver != null) {
            autoSaver.shutdown();
        }
    }

    // Reads the saved file. A damaged file is kept under another name and the program starts with samples.
    private SavedState loadSavedState(BoardStorage storage) {
        try {
            return storage.load();
        } catch (IOException e) {
            try {
                storage.moveAside();
            } catch (IOException ignored) {
                // nothing more we can do
            }
            showError(bundle.getString("alert.error.load"), e.getMessage());
            return null;
        }
    }

    private void restoreWindow(WindowSettings window) {
        if (window == null || window.width() < MIN_WIDTH || window.height() < MIN_HEIGHT) {
            return; // nothing usable saved: keep the default size
        }
        stage.setWidth(window.width());
        stage.setHeight(window.height());

        // Only restore the position if that spot is still on a screen (the monitor may be gone).
        if (!Screen.getScreensForRectangle(window.x(), window.y(), window.width(), window.height()).isEmpty()) {
            stage.setX(window.x());
            stage.setY(window.y());
        }
        stage.setMaximized(window.maximized());
    }

    // The window settings to save. While the window is maximized (or minimized) its position and size
    // are not meaningful, so we keep the last normal ones: un-maximizing still works after a restart.
    private WindowSettings currentWindow() {
        boolean maximized = stage.isMaximized();
        if (maximized || stage.isIconified()) {
            WindowSettings normal = lastNormalWindow != null
                    ? lastNormalWindow
                    : new WindowSettings(100, 100, DEFAULT_WIDTH, DEFAULT_HEIGHT, false);
            return new WindowSettings(normal.x(), normal.y(), normal.width(), normal.height(), maximized);
        }
        lastNormalWindow = new WindowSettings(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight(), false);
        return lastNormalWindow;
    }

    private void showUnexpectedError(Throwable error) {
        System.err.println("Unexpected error: " + error); // one short line, no stack trace
        if (showingUnexpectedError) {
            return; // another error while the dialog is open: do not open a second dialog
        }
        showingUnexpectedError = true;
        try {
            String details = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            showError(bundle.getString("alert.error.unexpected"), details);
        } finally {
            showingUnexpectedError = false;
        }
    }

    private void showError(String header, String details) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(bundle.getString("alert.error.title"));
        alert.setHeaderText(header);
        alert.setContentText(details);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}