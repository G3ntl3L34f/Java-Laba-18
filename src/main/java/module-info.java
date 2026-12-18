module com.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.gson;

    opens com.example.view to javafx.fxml;
    opens com.example.model to com.google.gson;
    exports com.example;
}
