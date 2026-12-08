package com.example.pr4;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ControladorAñadirCita {
    @FXML
    private TextField campoFecha;

    @FXML
    private TextField campoHora;

    @FXML
    private TextField campoNombre;

    @FXML
    private Label textoNuevaCita;

    @FXML
    private ComboBox<String> campoServicio;

    @FXML
    private Button guardar;

    @FXML
    private Button cancelar;

    private ControladorPrincipal controladorPrincipal;

    public void setControladorPrincipal(ControladorPrincipal controladorPrincipal) {
        this.controladorPrincipal = controladorPrincipal;
    }
    @FXML
    protected void onGuardarClick() {
        String fecha = campoFecha.getText();
        String hora = campoHora.getText();
        String nombre = campoNombre.getText();
        String servicio = campoServicio.getValue();

        if (fecha.isEmpty() || hora.isEmpty() || nombre.isEmpty() || servicio == null) {
            mostrarVentanaError(GestorIdiomas.getTexto(31));
        } else if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}") || !hora.matches("\\d{2}:\\d{2}")) {
            mostrarVentanaError(GestorIdiomas.getTexto(32));
        } else {

            Cita nuevaCita = new Cita(fecha, hora, nombre, servicio);

            controladorPrincipal.agregarCita(nuevaCita);
            cerrarVentana();
            controladorPrincipal.mostrarVentanaConfirmacion(GestorIdiomas.getTexto(33));
        }
    }

    @FXML
    protected void onCancelarClick() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) campoFecha.getScene().getWindow();
        stage.close();
    }
    private void mostrarVentanaError(String mensaje){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(GestorIdiomas.getTexto(18));
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    public void actualizarIdioma(){
        textoNuevaCita.setText(GestorIdiomas.getTexto(22));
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
        guardar.setText(GestorIdiomas.getTexto(29));
        cancelar.setText(GestorIdiomas.getTexto(30));
    }
}
