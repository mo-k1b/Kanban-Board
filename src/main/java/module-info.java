module kanbanboard {
    requires javafx.controls;
    requires javafx.fxml;

    opens kanbanboard to javafx.fxml;
    opens kanbanboard.view to javafx.fxml;
    exports kanbanboard;
    exports kanbanboard.view;
}