package com.example.proyectomultimedia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("MenuPrincipal.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        scene.getRoot().setOpacity(0);
        MenuPrincipalController controlador=fxmlLoader.getController();
        controlador.iniciarVentana();
        //Este código es para hacer una animación de entrada para la ventana
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(Duration.millis(750), scene.getRoot());
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();//Se reproduce la animación
        stage.setFullScreenExitHint("");//Se quita la pista de pantalla completa para facilitar la visión del usuario
        stage.setFullScreen(true);
        stage.setTitle("MenuPrincipal");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}