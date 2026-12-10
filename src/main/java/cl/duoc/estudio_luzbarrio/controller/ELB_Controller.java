package cl.duoc.estudio_luzbarrio.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ELB_Controller {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
