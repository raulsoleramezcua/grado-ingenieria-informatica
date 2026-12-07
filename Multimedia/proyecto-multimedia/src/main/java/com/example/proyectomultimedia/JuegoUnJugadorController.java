package com.example.proyectomultimedia;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class JuegoUnJugadorController {
   @FXML
    public VBox rootVBox;
    private int opcionSeleccionada; //Entero con la opción seleccionada por el usuario(1,2,3)
    private Color colorElegido; //Color que ha elegido el usuario
    private Double numPreguntasTotales; //Numero de preguntas totales según la opción que ha seleccionado el usuario
    //Se utiliza Double porque la barra de progreso funciona solo con Double,así se divide según las preguntas totales
    private double valorInicial=0.0; //Valor inicial de la barra de progreso
    private double numCorta=10; //Numero de preguntas para la opción corta
    private double numMedia=20; //Numero de preguntas para la opción media
    private double numLarga=30; //Numero de preguntas para la opción larga
    private double valorActual=0.0; //Valor actual de la barra de progreso
    private int numPregunta=0; //Número de la pregunta actual
    private PauseTransition tiempo=null; //Se utiliza para esperar un cierto tiempo para mostrar la pregunta
    @FXML
    private Circle circuloJugador; //Avatar del jugador
    @FXML
    private ProgressBar barra; //Barra de progreso de las preguntas
    @FXML
    private Text numRestantes; //Número de preguntas que quedan por responder
    @FXML
    private Button botonSalir; //Referencia de la interfaz al botón salir
    @FXML
    private Text contadorTiempo; //Texto para mostrar el tiempo que queda
    private int segundosRestantes = 5; //Segundos que tarda la pregunta en aparecer
    private javafx.animation.Timeline contadorTimeline; //Se utiliza para poder mostrar los segundos restantes para que aparezca la pregunta
    @FXML
    private ImageView imagenCronometro; //Aquí se mostrará la imagen del cronometro
    private AudioClip sonidoBoton; //Sonido de los botones
    private int numAciertos=0; //Número de preguntas acertadas
    private ArrayList<Integer> preguntasContestadas=new ArrayList<>(); //Vector donde se guarda el número de la pregunta para que no salgan repetidas

    public int getOpcionSeleccionada() {
        return opcionSeleccionada;
    }

    public void setOpcionSeleccionada(int opcionSeleccionada) {
        this.opcionSeleccionada = opcionSeleccionada;
    }

    public Color getColorElegido() {
        return colorElegido;
    }

    public void setColorElegido(Color colorElegido) {
        this.colorElegido = colorElegido;
    }

    public Circle getCirculoJugador() {
        return circuloJugador;
    }

    /**
     * Este método se utiliza para básicamente asignar los valores iniciales,así como el color del avatar del jugador
     * el número de preguntas totales y restantes según la opción escogida,y se le asigna el número de divisiones a la barra
     * y luego llama al método enseñarPregunta que es cuando comienza el juego
     * @param valor
     */
    public void iniciarJuego(Color valor){
        circuloJugador.fillProperty().set(valor);//Se asigna el color al avatar
        if(opcionSeleccionada==1){
            numPreguntasTotales=numCorta;
            numRestantes.setText(numPreguntasTotales.toString());
        } else if (opcionSeleccionada==2) {
            numPreguntasTotales=numMedia;
            numRestantes.setText(numPreguntasTotales.toString());
        }else if(opcionSeleccionada==3){
            numPreguntasTotales=numLarga;
            numRestantes.setText(numPreguntasTotales.toString());
        }
        //Aquí se asigna el número de divisiones para que aumente la barra
        barra.setProgress(valorInicial/numPreguntasTotales);
        enseñarPregunta();
    }

    /**
     * En este método se abre la ventana de la pregunta,la actual se queda abierta y la pregunta se superpone en pantalla
     * completa
     */
    void abrirVentanaPregunta() {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Pregunta.fxml"));
                Scene nuevaEscena = new Scene(loader.load());

                Stage nuevaVentana = new Stage();

                //Esta línea se utiliza para que el usuario no pueda cerrar ni minimizar la ventana con los controles de arriba a la derecha
                nuevaVentana.initStyle(javafx.stage.StageStyle.UNDECORATED);

                nuevaVentana.setScene(nuevaEscena);
                nuevaVentana.setTitle("Pregunta " + numPregunta);

                //Animación de aparición
                nuevaEscena.getRoot().setOpacity(0);
                javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(Duration.millis(750), nuevaEscena.getRoot());
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();

                //Configurar el controlador
                PreguntaController controlador = loader.getController();
                controlador.setJuegoUnJugadorController(this);
                controlador.setVentanaPuntuacion((Stage) barra.getScene().getWindow());
                controlador.setNumPreguntas(String.valueOf(numPregunta));
                controlador.construirVentana(preguntasContestadas);

                nuevaVentana.setFullScreen(true);
                nuevaVentana.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
    }

    /**
     * Este método aumenta el valor de la barra de progreso y lo modifica mostrando que el usuario ha acertado otra
     * pregunta,manteniendo el número de divisiones por cada
     */
    @FXML
    void aumentarPresionado(){
        Double numConvetido=Double.parseDouble(numRestantes.getText());
        if(numConvetido>0) {
            if (opcionSeleccionada == 1) {
                valorActual += 1.0 / numCorta;
                numAciertos+=1;
            } else if (opcionSeleccionada == 2) {
                valorActual += 1.0 / numMedia;
                numAciertos+=1;
            } else if (opcionSeleccionada == 3) {
                valorActual += 1.0 / numLarga;
                numAciertos+=1;
            }
            barra.setProgress(valorActual);
        }
    }

    /**
     * Este método prepara la ventana para abrir la siguiente pregunta
     */
    void enseñarPregunta(){
            if(numPregunta!=0) {
                //Debido a que hay que mostrar un texto primero hay que convertirlo,modificarlo y luego mostrarlo convirtiendolo de nuevo
                Double numConvetido = Double.parseDouble(numRestantes.getText());
                numConvetido--;
                numRestantes.setText(String.valueOf(numConvetido));
            }
            numPregunta++;

            segundosRestantes = 5;//Segundos para que salga la siguiente pregunts
            double restantes=Double.parseDouble(numRestantes.getText());//Se calcula si quedan preguntas restantes
            if(restantes==0){
                terminarPartida();//Si no hay preguntas restantes termina la partida
            }else {
                //Mostrar contador inicial
                contadorTiempo.setText(String.valueOf(segundosRestantes));

                //Crear Timeline para contar segundos
                contadorTimeline = new javafx.animation.Timeline(
                        //Cada segundo se modificará el contador y se mostrará
                        new javafx.animation.KeyFrame(Duration.seconds(1), e -> {
                            segundosRestantes--;
                            contadorTiempo.setText(String.valueOf(segundosRestantes));
                            if (segundosRestantes <= 0) {
                                contadorTimeline.stop();
                            }
                        })
                );
                contadorTimeline.setCycleCount(segundosRestantes);
                contadorTimeline.play();//Empieza a contar hacia atrás los segundos

                tiempo = new PauseTransition(Duration.seconds(segundosRestantes));
                tiempo.setOnFinished(event -> abrirVentanaPregunta());//Cuando acabe el contador mostrará la pregunta
                tiempo.play();
            }
    }

    /**
     * Al pulsar el botón de salir en mitad de la partida,saldrá directamente al menú principal,si el contador
     * para que salga la siguiente pregunta está activo se para,para que no salgan más preguntas
     */
    @FXML
    void cancelarPartida(){
        sonidoBoton.play();
        try {
            if(tiempo!=null){
                tiempo.stop();//Para el contador de tiempo
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuPrincipal.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Menú principal");
            MenuPrincipalController controlador = loader.getController();
            controlador.iniciarVentana();
            stage.setFullScreenExitHint("");
            stage.setFullScreen(true);
            stage.show();
            Stage stage2 = (Stage) botonSalir.getScene().getWindow();
            stage2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Este método sirve para asignar una imagen,al ImageView de esta clase,que es una imagen de un cronometro
     * @param ruta, la ruta donde esta guardada la imagen
     */
    void setImagenCronometro(String ruta){
        File file = new File(ruta);
        if (file.exists()) {//Se comprieba si existe
            Image imagen = new Image(file.toURI().toString());
            imagenCronometro.setImage(imagen);
        } else {
            System.out.println("No se encontró el archivo: " + file.getAbsolutePath());
        }
    }

    /**
     * Este método es llamado antes de abrir esta ventana para aplicarle estilos y el sonido a los botones,también para
     * mostrar la transición cuando aparece la nueva ventana
     */
    void iniciarVentana(){
        rootVBox.getStylesheets().add(getClass().getResource("/com/example/proyectomultimedia/css/puntuacion.css").toExternalForm());
        rootVBox.setOpacity(0);
        File archivo = new File("Multimedia/sonido-boton.mp3");
        sonidoBoton = new AudioClip(archivo.toURI().toString());
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), rootVBox);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    /**
     * Cuando ya no quedan preguntas se llama a este método,que lo que hace es parecido a cancelar partida,para el
     * tiempo,y luego llama a una ventana que te muestra la puntuación que has obtenido
     */
    @FXML
    private void terminarPartida() {
        try {
            if(tiempo!=null){
                tiempo.stop();
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Puntuacion.fxml"));
            Scene nuevaEscena = new Scene(loader.load());
            Stage nuevaStage = new Stage();

            PuntuacionController controller = loader.getController();
            controller.iniciarVentana();
            //Se le proporciona el número de aciertos y el total de preguntas contestadas
            controller.setPuntuacion(numAciertos, preguntasTotales());
            nuevaStage.setFullScreenExitHint("");
            nuevaStage.setFullScreen(true);
            nuevaStage.setScene(nuevaEscena);
            nuevaStage.setTitle("Resultado");
            Stage stage2 = (Stage) botonSalir.getScene().getWindow();
            stage2.close();
            nuevaStage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Este método calcula el número de preguntas totales según la opción escogida por el usuario
     * @return
     */
    int preguntasTotales(){
        if(opcionSeleccionada==1){
            return ((int) numCorta);
        } else if (opcionSeleccionada==2) {
            return ((int) numMedia);
        }else if(opcionSeleccionada==3){
            return ((int) numLarga);
        }
        else return 0;
    }
}
