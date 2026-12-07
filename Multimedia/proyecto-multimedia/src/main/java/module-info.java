module com.example.proyectomultimedia {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;


    opens com.example.proyectomultimedia to javafx.fxml;
    exports com.example.proyectomultimedia;
}