package common;

import aplicacion.App;
import controllers.FMascotaController;
import controllers.VAltaController;
import controllers.VPrincipalController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneNavegator {

    private static Stage stage;

    public static void setStage(Stage stage) {
        SceneNavegator.stage = stage;
    }
    public static void navigateToInjection(String fxml, String title) {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/Views/" + fxml));

        fxmlLoader.setControllerFactory(type -> {
            switch (fxml) {
                case "principal-view.fxml":   return new VPrincipalController();
                case "alta-view.fxml":    return new VAltaController();
                case "mascota-view.fxml": return new FMascotaController();
            }
            throw new IllegalArgumentException("Vista no soportada: " + fxml);
        });

        try {

            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.setMinWidth(scene.getRoot().prefWidth(-1));
            stage.setMinHeight(scene.getRoot().prefHeight(-1));
            stage.sizeToScene();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


}
}
