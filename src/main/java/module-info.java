module kanbanboard {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.json;

    opens kanbanboard to javafx.fxml;
    opens kanbanboard.view to javafx.fxml;
    exports kanbanboard;
}