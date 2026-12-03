module org.kanbanboard {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.kanbanboard to javafx.fxml;
    exports org.kanbanboard;
}