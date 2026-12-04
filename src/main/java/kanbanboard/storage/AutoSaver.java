package kanbanboard.storage;

import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.util.Duration;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Saves the board in the background, shortly after it has changed.
 */
public class AutoSaver {

    private final BoardStorage storage;
    private final Supplier<SavedState> snapshot;   // takes the state; always called on the JavaFX thread
    private final Consumer<String> errorHandler;   // shows an error; always called on the JavaFX thread

    // One background thread does the writing, so the window never waits for the disk.
    // It is a "daemon" thread: it can never keep the program alive after the window is closed.
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "board-saver");
        thread.setDaemon(true);
        return thread;
    });

    // Waits half a second after the last change, so a burst of changes (like one drag) is saved once.
    private final PauseTransition delay = new PauseTransition(Duration.millis(500));

    // So a problem that repeats (for example a full disk) shows only ONE error dialog.
    private boolean errorShown;

    public AutoSaver(BoardStorage storage, Supplier<SavedState> snapshot, Consumer<String> errorHandler) {
        this.storage = storage;
        this.snapshot = snapshot;
        this.errorHandler = errorHandler;
        delay.setOnFinished(event -> saveInBackground());
    }

    // Call this after every change of the board.
    public void requestSave() {
        delay.playFromStart();
    }

    private void saveInBackground() {
        // The cards belong to the screen, so they are read HERE, on the JavaFX thread.
        // The background thread only gets plain data and writes it.
        SavedState state = snapshot.get();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws IOException {
                storage.save(state);
                return null;
            }
        };
        task.setOnSucceeded(event -> errorShown = false);
        task.setOnFailed(event -> {
            if (!errorShown) {
                errorShown = true;
                errorHandler.accept(task.getException().getMessage());
            }
        });
        executor.execute(task);
    }

    // Called when the program closes: let a running save finish, then write the final state.
    public void shutdown() {
        delay.stop();
        executor.shutdown();
        try {
            executor.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        try {
            storage.save(snapshot.get());
        } catch (IOException e) {
            System.err.println("Could not save the board: " + e.getMessage());
        }
    }
}