package com.example.proyectomultimedia;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class MultijugadorLocalController {
    @FXML
    private Button cortaButton;

    @FXML
    private Button mediaButton;

    @FXML
    private Button largaButton;

    @FXML
    private ColorPicker colorPicker;

    @FXML
    private Color colorElegido;

    @FXML
    private Button atrasSatanas;

    private int opcionSeleccionada=-1;

    @FXML
    protected void onCortaButtonClick(){
        opcionSeleccionada=1;
    }

    @FXML
    protected void onMediaButtonClick(){
        opcionSeleccionada=2;
    }

    @FXML
    protected void onCortaLargaClick(){
        opcionSeleccionada=3;
    }

    @FXML
    protected void onColorPickerClick(){
        colorElegido=colorPicker.getValue();
        System.out.println(colorElegido.toString());
    }
    @FXML
    protected void onAtrasClick(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuPrincipal.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Menu Principal");
            MenuPrincipalController controlador = loader.getController();
            controlador.iniciarVentana();
            stage.setFullScreen(true);
            stage.show();
            Stage stage2 = (Stage) atrasSatanas.getScene().getWindow();
            stage2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
