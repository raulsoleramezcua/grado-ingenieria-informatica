package com.example.pr4;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ControladorModificarCita {

    @FXML
    private TextField campoFecha;
    @FXML
    private TextField campoHora;
    @FXML
    private TextField campoNombre;
    @FXML
    private ComboBox<String> campoServicio;
    @FXML
    private Label textoTitulo;
    @FXML
    private Button botonGuardar;
    @FXML
    private Button botonCancelar;

    private Cita cita; // Cita que se está modificando
    private ControladorPrincipal controladorPrincipal; // Referencia al controlador principal

    public void inicializar(ControladorPrincipal controladorPrincipal, Cita cita) {
        actualizarIdioma();
        this.controladorPrincipal = controladorPrincipal;
        this.cita = cita;

        //Pre-rellenar los campos con los datos de la cita
        campoFecha.setText(cita.getFecha());
        campoHora.setText(cita.getHora());
        campoNombre.setText(cita.getNombreCliente());
        campoServicio.setValue(cita.getServicio());
    }

    @FXML
    public void guardarCambios() {
        String fecha=campoFecha.getText();
        String hora=campoHora.getText();
        String nombre=campoNombre.getText();
        String servicio=campoServicio.getValue();

        if (fecha.isEmpty() || hora.isEmpty() || nombre.isEmpty() || servicio == null) {
            mostrarVentanaError(GestorIdiomas.getTexto(31));
        }else if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}") || !hora.matches("\\d{2}:\\d{2}")) {
            mostrarVentanaError(GestorIdiomas.getTexto(32));
        }else {
            cita.setFecha(campoFecha.getText());
            cita.setHora(campoHora.getText());
            cita.setNombreCliente(campoNombre.getText());
            cita.setServicio(campoServicio.getValue());

            controladorPrincipal.actualizarVista();

            Stage stage = (Stage) campoFecha.getScene().getWindow();
            stage.close();

            controladorPrincipal.mostrarVentanaConfirmacion(GestorIdiomas.getTexto(39));
        }

    }
    @FXML
    public void onCancelarClick() {
        Stage stage = (Stage) campoFecha.getScene().getWindow();
        stage.close();
    }
    public void actualizarIdioma(){
        textoTitulo.setText(GestorIdiomas.getTexto(38));
        campoFecha.setPromptText(GestorIdiomas.getTexto(23));
        campoHora.setPromptText(GestorIdiomas.getTexto(24));
        campoNombre.setPromptText(GestorIdiomas.getTexto(9));
        campoServicio.setPromptText(GestorIdiomas.getTexto(25));
        campoServicio.getItems().clear();
        campoServicio.getItems().addAll(
                GestorIdiomas.getTexto(26),
                GestorIdiomas.getTexto(27),
                GestorIdiomas.getTexto(28)
        );
        botonGuardar.setText(GestorIdiomas.getTexto(37));
        botonCancelar.setText(GestorIdiomas.getTexto(30));
    }
    public void mostrarVentanaError(String mensaje){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(GestorIdiomas.getTexto(18));
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

