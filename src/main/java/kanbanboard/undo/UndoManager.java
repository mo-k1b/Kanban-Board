package kanbanboard.undo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Keeps two stacks of actions: what can be undone, and what can be redone.
 * An action is just two pieces of code: one that does it, and one that takes it back.
 */
public class UndoManager {

    private record Action(Runnable doIt, Runnable undoIt) {
    }

    private final Deque<Action> undoStack = new ArrayDeque<>();
    private final Deque<Action> redoStack = new ArrayDeque<>();

    // Performs a new action and remembers it. A new action ends the redo history.
    public void run(Runnable doIt, Runnable undoIt) {
        doIt.run();
        undoStack.push(new Action(doIt, undoIt));
        redoStack.clear();
    }

    // Does nothing when there is nothing to undo.
    public void undo() {
        if (!undoStack.isEmpty()) {
            Action action = undoStack.pop();
            action.undoIt().run();
            redoStack.push(action);
        }
    }

    // Does nothing when there is nothing to redo.
    public void redo() {
        if (!redoStack.isEmpty()) {
            Action action = redoStack.pop();
            action.doIt().run();
            undoStack.push(action);
        }
    }
}
