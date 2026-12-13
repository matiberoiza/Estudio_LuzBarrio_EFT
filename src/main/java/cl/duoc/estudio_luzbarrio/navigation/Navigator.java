package cl.duoc.estudio_luzbarrio.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class Navigator {
    private static Stage mainStage;
    private Navigator() {
    }

    public static void setStage(Stage stage) {
        mainStage = stage;
        mainStage.setMinWidth(720);
        mainStage.setMinHeight(480);
    }

    public static void showView(String fxml, String title) {
        if(mainStage == null) {
            throw new IllegalStateException("La ventana principal no esta configurada");
        }
        URL resource = Navigator.class.getResource("/cl/duoc/estudio_luzbarrio/view/" + fxml);
        if(resource == null) {
            throw new IllegalArgumentException("No se encontro la vista: " + fxml);
        }
        try {
            Parent root = new FXMLLoader(resource).load();
            Scene scene = new Scene(root, 900, 580);
            URL css = Navigator.class.getResource("/cl/duoc/estudio_luzbarrio/view/styles.css");
        if(css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        mainStage.setTitle(title);
        mainStage.setScene(scene);
        mainStage.show();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar la vista " + fxml, e);
        }
    }
}
