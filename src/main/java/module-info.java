module com.gestionpadel.gestionpadel {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.gestionpadel.gestionpadel to javafx.fxml;
    // Necesario para que las TableView puedan leer los getters de los modelos
    opens model to javafx.base;

    exports com.gestionpadel.gestionpadel;
}
