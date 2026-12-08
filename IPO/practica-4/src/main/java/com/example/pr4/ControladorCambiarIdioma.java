package com.example.pr4;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.List;

public class ControladorCambiarIdioma {

    @FXML
    private ComboBox<String> comboIdiomas;

    @FXML
    private ImageView imagenBandera;

    @FXML
    private Text tituloIdioma;

    @FXML
    private Text textoIdioma;

    @FXML
    private Button botonGuardar;

    private ControladorPrincipal controladorPrincipal;

    public void inicializar(ControladorPrincipal controladorPrincipal) {
        this.controladorPrincipal = controladorPrincipal;

        //Cargar idiomas en el ComboBox
        List<String> idiomas = GestorIdiomas.getIdiomasDisponibles();
        comboIdiomas.getItems().addAll(idiomas);
        comboIdiomas.setValue(GestorIdiomas.getIdiomaActual());

        actualizarIdioma();
        actualizarBandera();
    }

    @FXML
    public void guardarCambios() {
        String idiomaSeleccionado = comboIdiomas.getValue();
        GestorIdiomas.cargarIdioma(idiomaSeleccionado);

        controladorPrincipal.actualizarIdioma();

        Stage stage = (Stage) comboIdiomas.getScene().getWindow();
        stage.close();
    }

    public void actualizarIdioma() {
        tituloIdioma.setText(GestorIdiomas.getTexto(7));
        textoIdioma.setText(GestorIdiomas.getTexto(36));
        botonGuardar.setText(GestorIdiomas.getTexto(37));
        String rutaBandera = GestorIdiomas.getRutaImagen(0);
        Image imagen = new Image("file:"+rutaBandera);
        imagenBandera.setImage(imagen);
    }
    public void actualizarBandera(){
        Image imagen=new Image("file:Imagenes/bandera_"+comboIdiomas.getValue()+".png");
        imagenBandera.setImage(imagen);
        imagenBandera.setFitHeight(20);
        imagenBandera.setFitWidth(30);
        imagenBandera.setPreserveRatio(false);
        imagenBandera.setSmooth(true);
    }
}
