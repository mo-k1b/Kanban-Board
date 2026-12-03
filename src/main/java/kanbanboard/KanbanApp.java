package kanbanboard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ResourceBundle;

public class KanbanApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // All visible text comes from resources/kanbanboard/messages.properties
        ResourceBundle bundle = ResourceBundle.getBundle("kanbanboard.messages");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kanbanboard/board.fxml"), bundle);
        Parent root = loader.load();

        stage.setTitle(bundle.getString("app.title"));
        stage.setScene(new Scene(root, 1100, 700));
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}