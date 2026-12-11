package kanbanboard;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import kanbanboard.model.CardData;
import kanbanboard.storage.BoardStorage;
import kanbanboard.view.BoardController;
import kanbanboard.view.ViewUtils;
import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;


public class KanbanApp extends Application {

    private ResourceBundle bundle;
    private BoardStorage storage;
    private BoardController controller;


    private boolean saveErrorShown;

    private boolean showingUnexpectedError;

    @Override
    public void start(Stage stage) throws IOException {
        bundle = ResourceBundle.getBundle("kanbanboard.messages");

        // Any exception that couldn't be handled ends up here.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                Platform.runLater(() -> showUnexpectedError(error)));

        storage = new BoardStorage(BoardStorage.defaultFile());
        List<List<CardData>> saved = loadSavedBoard(); // null on the first start or after a damaged file

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kanbanboard/board.fxml"), bundle);
        Parent root = loader.load();
        controller = loader.getController();
        controller.loadBoard(saved);

        stage.setTitle(bundle.getString("app.title"));
        stage.setScene(new Scene(root, 1100, 700));
        stage.setMinWidth(800);
        stage.setMinHeight(500);

        controller.setOnBoardChanged(this::save);

        stage.getIcons().add(new Image(
                getClass().getResourceAsStream("/kanbanboard/logo.png")));

        stage.show();
    }

    @Override
    public void stop() {
        if (controller == null) {
            return;
        }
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
                Platform.runLater(() ->
                        ViewUtils.showError(bundle, bundle.getString("alert.error.save"), e.getMessage()));
            }
        }
    }

    private List<List<CardData>> loadSavedBoard() {
        try {
            return storage.load();
        } catch (IOException e) {
            try {
                storage.moveAside();
            } catch (IOException ignored) {}
            ViewUtils.showError(bundle, bundle.getString("alert.error.load"), e.getMessage());
            return null;
        }
    }

    private void showUnexpectedError(Throwable error) {
        System.err.println("Unexpected error: " + error); // one short line, no stack trace
        if (showingUnexpectedError) {
            return;
        }
        showingUnexpectedError = true;
        try {
            String details = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            ViewUtils.showError(bundle, bundle.getString("alert.error.unexpected"), details);
        } finally {
            showingUnexpectedError = false;
        }
    }

}
