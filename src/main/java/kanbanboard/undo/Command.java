package kanbanboard.undo;

/**
 * One user action that can be done and taken back.
 * "Redo" simply calls execute() again.
 */
public interface Command {

    void execute();

    void undo();
}