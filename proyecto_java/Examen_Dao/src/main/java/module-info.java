module com.example.examen_dao {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.examen_dao to javafx.fxml;
    opens com.example.examen_dao.model to javafx.fxml;
    opens com.example.examen_dao.dao to javafx.fxml;

    exports com.example.examen_dao;
    exports com.example.examen_dao.model;
    exports com.example.examen_dao.dao;
}
