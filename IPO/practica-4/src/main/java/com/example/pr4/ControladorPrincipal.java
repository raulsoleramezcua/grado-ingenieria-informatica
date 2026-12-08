package com.example.pr4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class ControladorPrincipal {

    //En esta estructura se guardan las citas en memoria
    private ObservableList<Cita> listaCitas;

    @FXML
    private Text Titulo;
    @FXML
    private Text Bienvenido;
    @FXML
    private MenuBar menuBar;
    @FXML
    private Button botonBuscar;
    @FXML
    private TextField textoBusqueda;
    @FXML
    private Text textoCitas;
    @FXML
    private VBox contenedorCitas;
    @FXML
    private ImageView Imagen1;
    @FXML
    private ImageView Logo;


    protected void onbotonAñadirClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("añadir-cita.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(GestorIdiomas.getTexto(20));
            ControladorAñadirCita controladorAñadir = loader.getController();
            controladorAñadir.setControladorPrincipal(this);
            controladorAñadir.actualizarIdioma();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        GestorIdiomas.cargarIdioma(GestorIdiomas.getIdiomaActual());
        listaCitas = FXCollections.observableArrayList();

        cargarCitasDesdeArchivo();
        actualizarIdioma();
    }

    public void guardarCitasEnArchivo() {
        try (PrintWriter writer = new PrintWriter("citas.tsv")) {
            for (Cita cita : listaCitas) {
                writer.println(String.join("\t", cita.getFecha(), cita.getHora(), cita.getNombreCliente(), cita.getServicio()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cargarCitasDesdeArchivo() {
        try (BufferedReader reader = new BufferedReader(new FileReader("citas.tsv"))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split("\t");
                listaCitas.add(new Cita(datos[0], datos[1], datos[2], datos[3]));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void agregarCita(Cita cita) {
        listaCitas.add(cita);
        mostrarCita(cita);
    }

    @FXML
    protected void onOpcionAñadir() {
        onbotonAñadirClick();
    }

    @FXML
    public void onBotonbuscarClick() {
        //Limpia el contenedor antes de mostrar los resultados
        contenedorCitas.getChildren().clear();

        //Verifica si hay texto en el campo de búsqueda
        if (!textoBusqueda.getText().isEmpty()) {
            for (Cita cita : listaCitas) {
                if (cita.getNombreCliente().toLowerCase().contains(textoBusqueda.getText().toLowerCase())) {
                    mostrarCita(cita);
                }
            }
            if(contenedorCitas.getChildren().isEmpty()){
                mostrarVentanaConfirmacion("No se han encontrado citas");
            }
        } else {
            for (Cita cita : listaCitas) {
                mostrarCita(cita);
            }
        }
    }

    public void mostrarCita(Cita cita) {
        HBox citaBox = new HBox();
        citaBox.setSpacing(90);
        citaBox.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-padding: 10; -fx-background-color: #ffffff;");
        citaBox.setAlignment(Pos.CENTER_LEFT);

        VBox datosCita = new VBox();
        datosCita.setSpacing(5);
        datosCita.getChildren().addAll(
                new Label(GestorIdiomas.getTexto(11) + cita.getFecha()),
                new Label(GestorIdiomas.getTexto(12 ) + cita.getHora()),
                new Label(GestorIdiomas.getTexto(13) + cita.getNombreCliente()),
                new Label(GestorIdiomas.getTexto(14) + cita.getServicio())
        );

        HBox botonesCita = new HBox();
        botonesCita.setSpacing(15);
        botonesCita.setAlignment(Pos.CENTER);

        Button modificarButton = new Button(GestorIdiomas.getTexto(15));
        modificarButton.setStyle("-fx-background-color: #6fa8dc; -fx-text-fill: white; -fx-border-radius: 5; -fx-background-radius: 5;");
        modificarButton.setOnAction(event -> abrirVentanaModificar(cita));

        Button eliminarButton = new Button(GestorIdiomas.getTexto(16));
        eliminarButton.setStyle("-fx-background-color: #ff6666; -fx-text-fill: white; -fx-border-radius: 5; -fx-background-radius: 5;");
        eliminarButton.setOnAction(event -> {
            listaCitas.remove(cita);
            contenedorCitas.getChildren().remove(citaBox);
            mostrarVentanaConfirmacion(GestorIdiomas.getTexto(17));
        });

        botonesCita.getChildren().addAll(modificarButton, eliminarButton);
        citaBox.getChildren().addAll(datosCita, botonesCita);
        contenedorCitas.getChildren().add(citaBox);
    }
    public void abrirVentanaModificar(Cita cita) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("modificar-cita.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(GestorIdiomas.getTexto(21));

            ControladorModificarCita controlador = loader.getController();
            controlador.inicializar(this, cita);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void actualizarVista() {
        contenedorCitas.getChildren().clear();
        for (Cita cita : listaCitas) {
            mostrarCita(cita);
        }
    }
    public void mostrarVentanaConfirmacion(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(GestorIdiomas.getTexto(18));
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public void onOpcionEliminarTodas(){
        listaCitas.remove(0,listaCitas.size());
        actualizarVista();
        mostrarVentanaConfirmacion(GestorIdiomas.getTexto(19));
    }
    public void actualizarIdioma(){
        Titulo.setText(GestorIdiomas.getTexto(1));
        Bienvenido.setText(GestorIdiomas.getTexto(2));
        menuBar.getMenus().get(0).setText(GestorIdiomas.getTexto(3));
        menuBar.getMenus().get(0).getItems().get(0).setText(GestorIdiomas.getTexto(4));
        menuBar.getMenus().get(0).getItems().get(1).setText(GestorIdiomas.getTexto(5));
        menuBar.getMenus().get(1).setText(GestorIdiomas.getTexto(6));
        menuBar.getMenus().get(1).getItems().get(0).setText(GestorIdiomas.getTexto(7));
        botonBuscar.setText(GestorIdiomas.getTexto(8));
        textoBusqueda.setPromptText(GestorIdiomas.getTexto(9));
        textoCitas.setText(GestorIdiomas.getTexto(10));
        contenedorCitas.getChildren().clear();
        actualizarVista();
        String rutaBandera = GestorIdiomas.getRutaImagen(0);
        Image imagen = new Image("file:"+rutaBandera);
        Imagen1.setImage(imagen);
        Image imagen2 = new Image("file:"+GestorIdiomas.getRutaImagen(1));
        Logo.setImage(imagen2);
    }
    public void onOpcionCambiarIdioma(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("internacionalizacion.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(GestorIdiomas.getTexto(7));
            ControladorCambiarIdioma controladorCambioIdioma = loader.getController();
            controladorCambioIdioma.inicializar(this);
            controladorCambioIdioma.actualizarIdioma();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}