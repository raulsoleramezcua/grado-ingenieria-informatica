package com.example.proyectomultimedia;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;

public class UnJugadorController {
    @FXML
    private Button cortaButton; //Botón de partida corta

    @FXML
    private Button mediaButton; //Botón de partida media

    @FXML
    private Button largaButton; //Botón de partida larga

    @FXML
    private ColorPicker colorPicker; //Para que el usuario escoja el color de su avatar

    @FXML
    private Color colorElegido; //Se guarda el color elegido por el usuario

    @FXML
    private Button botonAtras; //Botón para volver a la ventana anterior

    @FXML
    private Button botonEmpezar; //Botón para empezar la partida
    @FXML
    private VBox root; //Raíz de la ventana para aplicarle estilos

    private int opcionSeleccionada=-1; //Opción que ha seleccionado el usuario(corta,media,larga)

    AudioClip sonidoBoton; //Sonido al pulsar los botones

    /**
     * Se reproduce el sonido del botón y se modifica la opción que ha seleccionado el usuario
     */
    @FXML
    protected void onCortaButtonClick(){
        sonidoBoton.play();
        opcionSeleccionada=1;
    }

    /**
     * Se reproduce el sonido del botón y se modifica la opción que ha seleccionado el usuario
     */
    @FXML
    protected void onMediaButtonClick(){
        sonidoBoton.play();
        opcionSeleccionada=2;
    }

    /**
     * Se reproduce el sonido del botón y se modifica la opción que ha seleccionado el usuario
     */
    @FXML
    protected void onCortaLargaClick(){
        sonidoBoton.play();
        opcionSeleccionada=3;
    }

    /**
     * Se reproduce el sonido del botón y se modifica el color elegido por el usuario
     */
    @FXML
    protected void onColorPickerClick(){
        sonidoBoton.play();
        colorElegido=colorPicker.getValue();
    }

    /**
     * Botón para volver a la ventana anterior
     */
    @FXML
    protected void onAtrasClick(){
        try {
            sonidoBoton.play();//Reproduce el sonido del botón
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuPrincipal.fxml"));//Obtiene la interfaz
            Stage stage = new Stage();//Crea un nuevo stage
            stage.setScene(new Scene(loader.load()));//Carga la nueva escena
            stage.setTitle("Menú principal");//Le da un titulo a la ventana
            MenuPrincipalController controlador = loader.getController();//Carga el controlador del menú principal
            controlador.iniciarVentana();//Carga los estilos,etc.
            stage.setFullScreenExitHint("");//Para que no salga la notificación de pantalla completa
            stage.setFullScreen(true);//Lo pone en pantalla completa
            stage.show();//Se muestra la ventana
            //Mediante uno de los elementos de la ventana actual obtenemos la ventana y la cerramos
            Stage stage2 = (Stage) botonAtras.getScene().getWindow();
            stage2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Cuando se ejecuta el botón de comenzar se llama a este método,que cierra esta ventana y abre la de la partida
     */
    @FXML
    protected void pulsarEmpezar(){
        try {
            sonidoBoton.play();//Reproduce sonido
            Stage stage2 = (Stage) botonAtras.getScene().getWindow();//Obtiene esta ventana
            Scene escenaActual = stage2.getScene();
            Parent rootActual = escenaActual.getRoot();

            //Preparamos una transición
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), rootActual);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            //La reproducimos y cuando se acabe la transición abrimos la nueva ventana
            fadeOut.setOnFinished(event -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("JuegoUnJugador.fxml"));
                    Stage stage = new Stage();
                    stage.setScene(new Scene(loader.load()));
                    stage.setTitle("Elegir duración");
                    JuegoUnJugadorController controlador = loader.getController();
                    stage.setFullScreenExitHint("");
                    stage.setFullScreen(true);
                    //A la siguiente ventana le proporciona el color elegido y la opción seleccionada para ajustar la ventana
                    controlador.setColorElegido(colorElegido);
                    controlador.setOpcionSeleccionada(opcionSeleccionada);
                    controlador.iniciarJuego(colorElegido);
                    controlador.setImagenCronometro("Multimedia/cronometro.png");
                    controlador.iniciarVentana();
                    stage.show();
                    stage2.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            fadeOut.play();//Se reproduce la transición
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void setColorElegido(Color colorElegido) {
        this.colorElegido = colorElegido;
    }

    public void setOpcionSeleccionada(int opcionSeleccionada) {
        this.opcionSeleccionada = opcionSeleccionada;
    }

    /**
     * antes de mostrarse esta ventana se ejecuta este método,se le asignan valores por defecto al color del avatar y la
     * opción seleccionada por si al usuario se le olvida,se aplican los estilos y se asigna el sonido de los botones y
     * la animación de aparición
     */
    void iniciarVentana(){
        setColorElegido(Color.WHITE);
        setOpcionSeleccionada(1);
        root.getStylesheets().add(getClass().getResource("/com/example/proyectomultimedia/css/estilos.css").toExternalForm());
        root.setOpacity(0);
        File archivo = new File("Multimedia/sonido-boton.mp3");
        sonidoBoton = new AudioClip(archivo.toURI().toString());
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
}
