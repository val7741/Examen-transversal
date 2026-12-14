module com.example.examen_dao {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.examen_dao to javafx.fxml;
    exports com.example.examen_dao;
}