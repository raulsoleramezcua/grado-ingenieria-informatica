package com.example.proyectomultimedia;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;

public class MenuPrincipalController {

    @FXML
    private Button botonSalir;//Referencia al botón de la interfaz
    @FXML
    private VBox root;//Referencia a la raíz de la ventana para poder aplicar estilos
    @FXML
    private Text titulo; //Texto del titulo
    private AudioClip sonidoBoton;//Sonido del botón

    /**
     * Este método se ejecuta cuando el usuario pulsa la opción de un jugador,abriendose la ventana correspondiente
     */
    @FXML
    protected void onUnJugadorClick() {
        try {
            sonidoBoton.play();
            //Referencia al botón actual para obtener la escena y el root
            Stage stage2 = (Stage) botonSalir.getScene().getWindow();
            Scene escenaActual = stage2.getScene();
            Parent rootActual = escenaActual.getRoot();

            //Animación fade out sobre la escena actual
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), rootActual);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            //Cuando termina el fade out, cargamos la nueva escena
            fadeOut.setOnFinished(event -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("UnJugador.fxml"));//Se carga la interfaz
                    Scene nuevaEscena = new Scene(loader.load());//Se cargan escena y stage
                    Stage nuevaStage = new Stage();
                    nuevaStage.setScene(nuevaEscena);//Se asigna la nueva ventana
                    nuevaStage.setFullScreenExitHint("");//Se oculta la pista de la pantalla completa
                    nuevaStage.setFullScreen(true);//La nueva ventana estará también en pantalla completa
                    nuevaStage.setTitle("Elegir Duración");
                    UnJugadorController controlador = loader.getController(); //Carga el controlador del modo de juego
                    controlador.iniciarVentana();//Llama a este método del controlador para preparar la ventana
                    nuevaStage.show();//Se muestra la ventana

                    //Cierra la escena anterior después de mostrar la nueva
                    stage2.close();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            fadeOut.play();//Se reproduce el fadeOut de esta ventana

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Cierra el juego ya que este es el botón de salir del menú principal
     * Para que se escuche el sonido del botón tenemos que hacer un pequeño delay para cerrarlo
     */
    @FXML
    protected void onSalirClick(){
        sonidoBoton.play();
        PauseTransition delay = new PauseTransition(Duration.millis(300));//Esto para que se escuche el sonido al salir
        delay.setOnFinished(event -> {
            Stage stage = (Stage) botonSalir.getScene().getWindow();//Obtiene la ventana mediante un elemento de la misma
            stage.close();//Se cierra la ventana y por tanto el juego
        });
        delay.play();
    }

    /**
     * Este método se utiliza para preparar la ventana antes de mostrarla,para aplicarle los estilos o lo que haga falta
     * antes de que sea mostrada
     */
    void iniciarVentana(){
        //Se aplican estilos a la ventana
        root.getStylesheets().add(getClass().getResource("/com/example/proyectomultimedia/css/menuPrincipal.css").toExternalForm());
        //Se busca el archivo del sinido del botón
        File archivo = new File("Multimedia/sonido-boton.mp3");

        //Convertimos a URI y luego a String
        sonidoBoton = new AudioClip(archivo.toURI().toString());//Se le asigna el sonido del botón
        //Animación de aparición de la ventana
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), titulo);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        //Animación del texto al aparecer
        TranslateTransition slideDown = new TranslateTransition(Duration.seconds(1), titulo);
        slideDown.setFromY(-50); //empieza arriba
        slideDown.setToY(0); //vuelve a su posición

        ParallelTransition entrada = new ParallelTransition(fadeIn, slideDown);
        entrada.play();
    }
}