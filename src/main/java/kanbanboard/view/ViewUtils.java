package kanbanboard.view;

import javafx.scene.control.Alert;
import javafx.util.StringConverter;

import java.util.ResourceBundle;


public final class ViewUtils {

    public static <T extends Enum<T>> StringConverter<T> enumConverter(ResourceBundle bundle, String prefix) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : bundle.getString(prefix + value.name().toLowerCase());
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        };
    }

    public static void showError(ResourceBundle bundle, String header, String details) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(bundle.getString("alert.error.title"));
        alert.setHeaderText(header);
        alert.setContentText(details);
        alert.showAndWait();
    }
}
