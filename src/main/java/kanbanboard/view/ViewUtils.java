package kanbanboard.view;

import javafx.scene.control.Alert;
import javafx.util.StringConverter;

import java.util.ResourceBundle;

/**
 * Small helpers shared by the windows of the program.
 */
public final class ViewUtils {

    private ViewUtils() {
    }

    // Shows an enum value in a drop-down using the text "prefix + value name", e.g. "priority.high".
    public static <T extends Enum<T>> StringConverter<T> enumConverter(ResourceBundle bundle, String prefix) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : bundle.getString(prefix + value.name().toLowerCase());
            }

            @Override
            public T fromString(String text) {
                return null; // never needed: the drop-downs are not editable
            }
        };
    }

    // Shows an error dialog and waits until the user closes it. "header" may be null.
    public static void showError(ResourceBundle bundle, String header, String details) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(bundle.getString("alert.error.title"));
        alert.setHeaderText(header);
        alert.setContentText(details);
        alert.showAndWait();
    }
}
