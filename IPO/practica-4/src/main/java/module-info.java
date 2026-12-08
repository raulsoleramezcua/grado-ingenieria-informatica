module com.example.pr4 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.almasb.fxgl.all;

    opens com.example.pr4 to javafx.fxml;
    exports com.example.pr4;
}