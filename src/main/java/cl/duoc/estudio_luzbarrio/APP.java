package cl.duoc.estudio_luzbarrio;

import cl.duoc.estudio_luzbarrio.navigation.Navigator;
import javafx.application.Application;

import javafx.stage.Stage;

public class APP extends Application {
    @Override
    public void start(Stage stage) {
        Navigator.setStage(stage);
        Navigator.showView("main-view.fxml", "Estudio fotografico luz de barrio");
    }
}
