package kanbanboard.undo;

import java.util.ArrayDeque;
import java.util.Deque;


public class UndoManager {

    private record Action(Runnable doIt, Runnable undoIt) {
    }

    private final Deque<Action> undoStack = new ArrayDeque<>();
    private final Deque<Action> redoStack = new ArrayDeque<>();

    public void run(Runnable doIt, Runnable undoIt) {
        doIt.run();
        undoStack.push(new Action(doIt, undoIt));
        redoStack.clear();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            Action action = undoStack.pop();
            action.undoIt().run();
            redoStack.push(action);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Action action = redoStack.pop();
            action.doIt().run();
            undoStack.push(action);
        }
    }
}
