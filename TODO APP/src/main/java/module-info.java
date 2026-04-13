module org.example.todo_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens org.example.todo_app to javafx.fxml;
    exports org.example.todo_app;
}