module cl.examen.lavaya {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.examen.lavaya to javafx.fxml;
    opens cl.examen.lavaya.controller to javafx.fxml;
    exports cl.examen.lavaya;
}