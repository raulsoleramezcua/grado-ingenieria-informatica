package com.example.proyectomultimedia;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;

public class PuntuacionController {
    @FXML
    private Label puntuacionLabel;//Texto donde aparecerá la puntuación
    @FXML
    private AnchorPane root;//Raíz de la ventana para aplicar estilos
    private int aciertos;//Número de aciertos
    private int total;//Número total de preguntas contestadas
    private AudioClip sonidoBoton;//Sonido de los botones

    /**
     * set para asignar el número de aciertos y las preguntas contestadas,y luego se asignan al texto de la puntuación
     * @param aciertos
     * @param total
     */
    public void setPuntuacion(int aciertos, int total) {
        this.aciertos = aciertos;
        this.total = total;
        puntuacionLabel.setText("Tu puntuación: " + aciertos + " / " + total);
    }

    /**
     * Botón para volver al menú principal
     */
    @FXML
    private void volverMenu() {
        try {
            sonidoBoton.play();

            //Referencia al botón actual para obtener la escena y el root
            Stage stage2 = (Stage) root.getScene().getWindow();
            Scene escenaActual = stage2.getScene();
            Parent rootActual = escenaActual.getRoot();

            //Animación fade out sobre la escena actual
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), rootActual);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            //Cuando termina el fade out, cargamos la nueva escena
            fadeOut.setOnFinished(event -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuPrincipal.fxml"));
                    Scene nuevaEscena = new Scene(loader.load());
                    Stage nuevaStage = new Stage();
                    nuevaStage.setScene(nuevaEscena);
                    nuevaStage.setFullScreenExitHint("");
                    nuevaStage.setFullScreen(true);
                    nuevaStage.setTitle("MenuPrincipal");
                    MenuPrincipalController controlador = loader.getController();
                    controlador.iniciarVentana();
                    nuevaStage.show();

                    //Cierra la escena anterior después de mostrar la nueva
                    stage2.close();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            fadeOut.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Se aplican estilos y el sonido de los botones,este método se llama antes de mostrar la ventana
     */
    void iniciarVentana(){
        root.getStylesheets().add(getClass().getResource("/com/example/proyectomultimedia/css/menuPrincipal.css").toExternalForm());
        File archivo = new File("Multimedia/sonido-boton.mp3");
        sonidoBoton = new AudioClip(archivo.toURI().toString());
    }
}
