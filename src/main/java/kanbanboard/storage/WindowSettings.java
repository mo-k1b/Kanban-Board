package kanbanboard.storage;

/**
 * Position and size of the main window, and whether it was maximized.
 */
public record WindowSettings(double x, double y, double width, double height, boolean maximized) {
}