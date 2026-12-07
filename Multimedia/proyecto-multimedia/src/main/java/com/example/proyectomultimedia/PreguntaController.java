package com.example.proyectomultimedia;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;

public class PreguntaController {
    @FXML
    private Text numPregunta; //Texto para mostrar el número de la pregunta
    @FXML
    private Button opcion1; //Primer boton
    @FXML
    private Button opcion2; //Segundo boton
    @FXML
    private Button opcion3; //Tercer boton
    @FXML
    private Button opcion4; //Cuarto boton
    private JuegoUnJugadorController controladorPuntuacion; //Referencia al controlador del juego
    private Stage ventanaPuntuacion; //Referencia a la ventana de la puntuación(se queda abierta en segundo plano)
    @FXML
    private Text textoPregunta; //Texto de la pregunta
    private int preguntas; //Número de preguntas totales para contestar,no por la opción seleccionada,si no el número total que hay almacenadas
    @FXML
    private VBox marcoMultimedia; //Aquí dentro insertaremos el contenido multimedia de la pregunta
    @FXML
    private VBox root; //Raíz de la ventana para aplicar estilos
    private MediaPlayer mediaPlayerActual = null; //MediaPlayer para reproducir audio o vídeo
    private AudioClip sonidoCorrecto; //Sonido de opción correcta
    private AudioClip sonidoIncorrecto; //Sonido de opción incorrecta


    /**
     * Si se pulsa una opción incorrecta se llama a este método
     */
    @FXML
    private void opcionPulsada(){
        //Espera cinco segundos antes de cerrar la ventana después de contestar la pregunta
        PauseTransition tiempo=new PauseTransition(Duration.seconds(5));
        tiempo.setOnFinished(event -> cerrarVentana());//Se cierra la ventana cuando pasan 5 segundos
        tiempo.play();//Se pone en marcha el contador
    }

    /**
     * Este método se llama antes de mostrar la pregunta,se le aplica estilos,se le asignan los sonidos a la pregunta,
     * se selecciona una pregunta al azar de entre las disponibles para mostrar,luego se lee de la respectiva carpeta
     * y se asigna el texto de la pregunta y los botones y también el contenido multimedia
     * @param preguntasContestadas ,vector que está en el controlador del juego,se utiliza para guardar las preguntas que ya han salido para que no vuelvan a salir repetidas
     */
    @FXML
    public void construirVentana(ArrayList<Integer> preguntasContestadas){
        //Se aplica el estilo
        root.getStylesheets().add(getClass().getResource("/com/example/proyectomultimedia/css/pregunta.css").toExternalForm());
        //Se le asigna el sonido a los botones
        File archivo = new File("Multimedia/sonido-correcto.mp3");
        sonidoCorrecto = new AudioClip(archivo.toURI().toString());
        File archivo2 = new File("Multimedia/sonido-incorrecto.mp3");
        sonidoIncorrecto = new AudioClip(archivo2.toURI().toString());
        //Se inicializa el número de preguntas totales que pueden salir
        inicializarNumeroPreguntas();
        //Se escoge una pregunta aleatoria
        Random random=new Random();
        Integer aleatorio=random.nextInt(preguntas)+1;
        //Se comprueba para que no salga repetida
        while(preguntasContestadas.contains(aleatorio)){
            aleatorio=random.nextInt(preguntas)+1;
        }
        //System.out.println("Número aleatorio: "+aleatorio);
        //Se añade al vector de preguntasContestadas para que no salga repetida en un futuro
        preguntasContestadas.add(aleatorio);
        //Se lee el archivo de la pregunta para prepararla
        leerArchivos(aleatorio.toString());
    }

    /**
     * Método llamado por opcionPulsada cuando pasan 5 segundos,al ser una opción incorrecta solo cierra la ventana
     * pero antes comprueba si hay video o audio activo,y si es así lo para y lo borra,para que no siga ocupando memoria
     * de fondo
     */
    private void cerrarVentana(){
        //System.out.println("opcion Incorrecta");
        detenerMedia();//Se detiene el contenido multimedia que haya activo
        Stage ventana = (Stage) opcion1.getScene().getWindow();
        controladorPuntuacion.enseñarPregunta();//Se vuelve a llamar a enseñarPregunta,para que siga el ciclo del juego
        ventanaPuntuacion.setFullScreen(true);
        ventana.close();
    }
    void setJuegoUnJugadorController(JuegoUnJugadorController ventana){
        controladorPuntuacion=ventana;
    }
    void setVentanaPuntuacion(Stage ventana){
        ventanaPuntuacion=ventana;
    }
    @FXML
    void setNumPreguntas(String texto){
        numPregunta.setText(texto);
    }

    /**
     * Este método se utiliza sobre todo para comprobar que lee correctamente los archivos
     * @param aleatorio ,el número de la pregunta que ha salido
     */
    public void leerArchivos(String aleatorio) {
        //System.out.println("Aleatorio: "+aleatorio);
        File carpetaSeleccionada = new File("Preguntas");
        //System.out.println("Ruta absoluta de la carpeta: " + carpetaSeleccionada.getAbsolutePath());

        if (carpetaSeleccionada.isDirectory()) {
            File[] archivos = carpetaSeleccionada.listFiles();
            if (archivos == null || archivos.length == 0) {
                //System.out.println("La carpeta está vacía o no se puede leer.");
            } else {
                /*
                System.out.println("Archivos encontrados:");
                for (File archivo : archivos) {
                    System.out.println(" - " + archivo.getName();
                 */
            }
            File archivoEncontrado = buscarArchivoEnCarpeta(carpetaSeleccionada,aleatorio);

            if (archivoEncontrado != null) {
                //System.out.println("Archivo encontrado: " + archivoEncontrado.getName());
                leerContenidoArchivo(archivoEncontrado);
            } else {
                System.out.println("No se encontró un archivo con el prefijo especificado.");
            }
        }
    }

    /**
     * Busca el archivo de la carpeta carrespondiente,para leer el contenido y mostrar la pregunta
     * @param carpeta ,la carpeta donde se almacenan las preguntas
     * @param prefijo ,es el número de la pregunta que ha salido
     * @return
     */
    public static File buscarArchivoEnCarpeta(File carpeta, String prefijo) {
        File[] archivos = carpeta.listFiles();
        if (archivos != null) {
            for (File archivo : archivos) {
                //System.out.println("Revisando archivo: " + archivo.getName());
                if (archivo.isFile()) {
                    String nombre = archivo.getName();
                    int posGuion=nombre.indexOf('_');
                    if(posGuion>0) {
                        Integer numeroPregunta = Integer.parseInt(nombre.substring(0, posGuion));
                        if (prefijo.equals(numeroPregunta.toString())) {
                            //System.out.println("Archivo encontrado: " + nombre);
                            return archivo;
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Este método se utiliza para rellenar la ventana de la pregunta,asignandole su texto,el texto de las opciones,dandole
     * las acciones a los botones para saber que respuesta es la correcta,y finalemente se le asigna multimedia al marco
     * multimedia
     * @param archivo ,este es el archivo txt con el contenido de la pregunta
     */
    public void leerContenidoArchivo(File archivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int c=-1;
            while ((linea = br.readLine()) != null) {
                //System.out.println(linea);
                c++;
                if(c==0){
                   textoPregunta.setText(linea);//Primero lee el texto de la pregunta y lo asigna
                }
                //Luego lee el texto que hay que asignarle a los botones y luego lo asigna
                else if(c==1){
                    opcion1.setText(linea);
                } else if (c==2) {
                    opcion2.setText(linea);
                } else if (c==3) {
                    opcion3.setText(linea);
                } else if (c==4) {
                    opcion4.setText(linea);
                }else if (c==5){
                    ajustarBotones(linea);
                }else{
                    //Finalmente se procede a asignar el contenido multimedia de la pregunta,ya que esta línea incluye el nombre del archivo que tiene que poner
                    construirMultimedia(linea);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Este método busca en la carpeta multimedia el nombre del archivo en la carpeta,para eso recorre todos los archivos
     * de la carpeta y comprueba con el nombre que le llega por la cabecera,como el nombre no tiene la extensión,al buscar
     * en la carpeta,se le quita la extensión antes de comparar,este es básicamente un método importante si no el que más,
     * porque luego utilizaremos MIME,porque en javaFX,para poder mostrar,audio,vídeo,o imagen hay que instanciar contenedores
     * diferentes,para esto utilizaremos MIME,según el tipo del MIME,determinaremos a que método llamar para instanciar el
     * contenedor que corresponda según el tipo de archivo multimedia
     * @param nombreArchivo Nombre del archivo a buscar sin la extensión
     */
    private void construirMultimedia(String nombreArchivo) {
        File carpeta=new File("Multimedia");//Busca la carpeta
        String nombreRealArchivo=null;
        if (carpeta.isDirectory()) {//comprueba si existe la carpeta
            File[] archivos = carpeta.listFiles();//Hace una lista con la carpeta,para buscar el archivo
            if (archivos == null || archivos.length == 0) {
                System.out.println("La carpeta está vacía o no se puede leer.");
            } else {
                //System.out.println("Archivos encontrados:");
                //Busca en cada archivo de la carpeta si el nombre coincide
                for (File archivo : archivos) {
                    //System.out.println(" - " + archivo.getName());
                    String nombre = archivo.getName();
                    int puntoIndex = nombre.lastIndexOf(".");
                    String nombreSinExtension=nombre.substring(0, puntoIndex);
                    if(nombreSinExtension.equals(nombreArchivo)){
                        nombreRealArchivo=archivo.getName();//Se le asigna todo el nombre,con la extensión incluida
                        break;
                    }
                }
            }
        }
        //Aquí utilizaremos MIME para saber de que tipo es el archivo multimedia,según su tipo,llamaremos a uno de los tres
        //métodos posibles para instanciar el contenedor que corresponda y mostrar el contenido en la pregunta
        try {
            // Obtener el tipo MIME
            File archivoMultimedia = new File("Multimedia", nombreRealArchivo);//busca el nombre del archivo encontrado
            Path filePath = archivoMultimedia.toPath();//Sacamos toda la ruta del archivo multimedia,lo necesitamos para saber su tipo MIME
            String mimeType = Files.probeContentType(filePath);//Aquí se guarda su tipo MIME
            //System.out.println(mimeType);

            //System.out.println("MIME detectado: " + mimeType);

            //Según el tipo MIME,se llama a uno de los métodos
            if (mimeType.startsWith("image")) {
                agregarImagen(archivoMultimedia);
            } else if (mimeType.startsWith("video")) {
                agregarVideo(archivoMultimedia);
            } else if (mimeType.startsWith("audio")) {
                agregarAudio(archivoMultimedia);
            } else {
                System.out.println("Formato no soportado: " + mimeType);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Si el tipo MIME del archivo es una imagen (como jpg o jpeg,incluso GIF) se llama a este método,en javaFX para
     * mostrar una imagen necesitas un ImageView,y al ImageView se le enlaza la imagen del archivo,le damos un tamaño
     * a la imagen y lo insertamos dentro del VBox llamado marcoMultimedia.
     * @param archivo Es el archivo con el contenido multimedia de la pregunta
     */
    private void agregarImagen(File archivo) {
        Image imagen = new Image(archivo.toURI().toString());//Imagen del archivo
        ImageView imageView = new ImageView(imagen);//Se enlaza la imagen al ImageView
        //imageView.setFitWidth(400);//Le damos tamaño
        imageView.setFitHeight(400);
        /*
            Preservamos el ratio,si lo hacemos de un tamaño fijo(que se puede) pero las imágenes(también aplica para el
            vídeo,saldrían demasiado deformes,por lo que lo hemos dejado así.
         */
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        marcoMultimedia.getChildren().add(imageView);//Insertamos el ImageView en el marco
    }

    /**
     * Si el tipo MIME del archivo es un vídeo (como MP4) se llama a este método,en javaFX para
     * mostrar un vídeo necesitas un MediaPlayer(para poder pausarlo o reproducirlo,es para controlarlo básicamente)
     * y un MediaView(para mostrarlo),y a este se le enlaza el vídeo del archivo,finalmente enlazamos el mediaPlayer
     * del vídeo con un atributo de esta clase,esto es para poder manipularlo desde otros métodos,
     * luego le damos un tamaño al vídeo y lo insertamos dentro del VBox llamado marcoMultimedia.
     * @param archivo Es el archivo con el contenido multimedia de la pregunta
     */
    private void agregarVideo(File archivo) {
        Media media = new Media(archivo.toURI().toString());//Vídeo del archivo
        MediaPlayer mediaPlayer = new MediaPlayer(media);//Se le enlaza el vídeo al MediaPlayer
        MediaView mediaView = new MediaView(mediaPlayer);//Para mostrar el vídeo,se le enlaza al MediaPlayer
        mediaPlayerActual=mediaPlayer;
        //Dado que en nuestros vídeos quedaba bien así,hemos decidido dejarlos con este tamaño,pero se puede modificar y
        //respetar el ratio original
        mediaView.setFitWidth(800);
        mediaView.setFitHeight(800);


        mediaPlayer.setAutoPlay(true);//Para que se reproduzca automáticamente
        marcoMultimedia.getChildren().add(mediaView);//Lo enlazamos al marco multimedia
    }

    /**
     * Si el tipo MIME del archivo es un audio (como MP3) se llama a este método,en javaFX para
     * mostrar un audio(y escucharlo) necesitas un MediaPlayer(para poder pausarlo o reproducirlo,es para controlarlo básicamente)
     * y un MediaView(para mostrarlo),y a este se le enlaza el vídeo del archivo,finalmente enlazamos el mediaPlayer
     * del audio con un atributo de esta clase,esto es para poder manipularlo desde otros métodos,
     * luego lo insertamos dentro del VBox llamado marcoMultimedia.
     * Como el audio no se muestra,construimos una barra de progreso con un botón para pausarlo y reproducirlo de nuevo,
     * además se puede usar el slider para poder reproducir el audio desde un punto específico,algo parecido a los
     * reproductores de música.
     * @param archivo Es el archivo con el contenido multimedia de la pregunta
     */
    private void agregarAudio(File archivo) {
        //Si ya hay un audio sonando, lo paramos y liberamos
        Media media = new Media(archivo.toURI().toString());
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        mediaPlayerActual = mediaPlayer;

        Button playPauseButton = new Button("▶");
        Slider progressSlider = new Slider();
        progressSlider.setPrefWidth(300);

        //Barra de progreso
        mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!progressSlider.isValueChanging() && mediaPlayer.getTotalDuration() != null) {
                double current = newTime.toSeconds();
                double total = mediaPlayer.getTotalDuration().toSeconds();
                progressSlider.setValue(current / total * 100);
            }
        });

        //Control del slider para moverse por el audio
        progressSlider.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
            if (!isChanging && mediaPlayer.getTotalDuration() != null) {
                double total = mediaPlayer.getTotalDuration().toSeconds();
                mediaPlayer.seek(Duration.seconds(progressSlider.getValue() / 100 * total));
            }
        });

        mediaPlayer.setAutoPlay(true);//Se reproduce automáticamente
        playPauseButton.setText("⏸");
        //Botón Play/Pause
        playPauseButton.setOnAction(e -> {
            MediaPlayer.Status status = mediaPlayer.getStatus();
            if (status == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
                playPauseButton.setText("▶");
            } else {
                mediaPlayer.play();
                playPauseButton.setText("⏸");
            }
        });

        //Cuando se termina el audio, volver a mostrar "▶"
        mediaPlayer.setOnEndOfMedia(() -> {
            playPauseButton.setText("▶");
            mediaPlayer.seek(Duration.ZERO);
            mediaPlayer.pause();
        });

        //Construcción visual centrada
        HBox controles = new HBox(10, playPauseButton, progressSlider);
        controles.setAlignment(Pos.CENTER);

        VBox reproductor = new VBox(10);
        reproductor.setAlignment(Pos.CENTER);
        reproductor.getChildren().addAll(new Label("Audio de la pregunta:"), controles);

        //Limpiamos y agregamos el nuevo reproductor
        marcoMultimedia.getChildren().clear();
        marcoMultimedia.getChildren().add(reproductor);
    }

    /**
     * Hace lo mismo que opcionPulsada(),pero llama al método cerrarVentanaCorrecta() para aumentar el contador de aciertos
     */
    private void opcionCorrecta(){
        PauseTransition tiempo=new PauseTransition(Duration.seconds(5));
        tiempo.setOnFinished(event -> cerrarVentanaCorrecta());
        tiempo.play();
    }
    private void ajustarBotones(String num){
        int numCorrecta = Integer.parseInt(num); //Opción correcta (1-4)
        //Se añaden los botones a una lista para poder iterarlos
        ArrayList<Button> botones = new ArrayList<>();
        botones.add(opcion1);
        botones.add(opcion2);
        botones.add(opcion3);
        botones.add(opcion4);

        //Indexación base 0, pero las opciones base 1,cuidado con los índices
        Button botonCorrecto = botones.get(numCorrecta - 1);//Nos quedamos con la opción correcta

        /*
        Iteramos la lista y le añadimos dos métodos,si es una opción incorrecta se le añade un método distinto de la
        opción correcta,pero a todas las opciones se les asigna el método desactivar botones,que servirá para que solo
        se pueda responder una vez,si no se hace esto,podrás responder infinitamente y empezarán a salir preguntas sin parar
         */

        for (int i = 0; i < botones.size(); i++) {
            Button boton = botones.get(i);
            if ((i + 1) == numCorrecta) {
                //Acción para la respuesta correcta
                /*
                Cuando la respuesta correcta sea pulsada se coloreará de verde y sonará de una manera concreta
                 */
                boton.setOnAction(e -> {
                    desactivarBotones();
                    boton.setStyle("-fx-background-color: #4CAF50;"); //Verde
                    opcionCorrecta();
                    sonidoCorrecto.play();
                });
            } else {
                //Acción para respuestas incorrectas
                /*
                Se colorea de rojo el botón al pulsar esta opción y reproduce un sonido concreto.
                Se colorea de rojo el botón al pulsar esta opción y reproduce un sonido concreto.
                 */
                boton.setOnAction(e -> {
                    desactivarBotones();
                    sonidoIncorrecto.play();
                    colorearRespuesta(boton, "#ff9999"); //rojo claro
                    PauseTransition paso2 = new PauseTransition(Duration.seconds(0.2));
                    paso2.setOnFinished(ev -> {
                        colorearRespuesta(boton, "#f44336"); //rojo fuerte
                        colorearRespuesta(botonCorrecto, "#4CAF50"); //verde correcto
                        opcionPulsada();
                    });
                    paso2.play();
                });
            }
        }
    }

    /**
     * Este método se llama cuando se pulsa en la opción correcta,la diferencia con cerrarVentana() es que este método
     * si que aumenta el contador de preguntas acertadas del juego,el resto,lo hace igual que el otro método
     */
    private void cerrarVentanaCorrecta(){
        //System.out.println("Opcion correcta");
        detenerMedia();
        Stage ventana = (Stage) opcion1.getScene().getWindow();
        controladorPuntuacion.aumentarPresionado();
        controladorPuntuacion.enseñarPregunta();
        ventanaPuntuacion.setFullScreenExitHint("");
        ventanaPuntuacion.setFullScreen(true);
        ventana.close();
    }


    private void colorearRespuesta(Button boton, String colorHex) {
        boton.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white;");
    }

    /**
     * Este método se llama antes de cerrar la ventana,para borrar el audio/vídeo que se esté reproduciendo para que no quede
     * en memoria de fondo de forma residual
     */
    private void detenerMedia() {
        if (mediaPlayerActual != null) {
            mediaPlayerActual.stop();
            mediaPlayerActual.dispose();
            mediaPlayerActual = null;
        }
    }

    /**
     * Este método se llama antes de mostrar la ventana,se utiliza para saber cuál es el número de preguntas totales que
     * hay almacenadas y que no se produzcan errores al generar el número aleatorio para elegir la pregunta que saldrá
     */
    public void inicializarNumeroPreguntas() {
        File carpeta = new File("Preguntas");
        if (carpeta.isDirectory()) {
            File[] archivos = carpeta.listFiles();
            preguntas = archivos != null ? archivos.length : 0;
        }
    }

    /**
     * Una vez se responda a la pregunta usando un botón,se llama a este método para evitar que se puedan pulsar más botones
     * después de responder una vez,para que no se produzcan errores en el programa
     */
    private void desactivarBotones() {
        opcion1.setDisable(true);
        opcion2.setDisable(true);
        opcion3.setDisable(true);
        opcion4.setDisable(true);
    }
}