package com.example.pr4;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("ventanaPrincipal.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1250, 800);
        try {
            GestorIdiomas.cargarIdioma(GestorIdiomas.getIdiomaActual());
        } catch (Exception e) {
            e.printStackTrace();
        }
        stage.setTitle(GestorIdiomas.getTexto(0));
        stage.setScene(scene);
        ControladorPrincipal controlador = fxmlLoader.getController();
        //Guardar citas al cerrar la aplicación
        stage.setOnCloseRequest(event -> {
            controlador.guardarCitasEnArchivo();
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}