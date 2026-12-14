package cl.examen.lavaya;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(loader.load(), 820, 640);

        scene.getStylesheets().add(Main.class.getResource("css/styles.css").toExternalForm());

        stage.setTitle("LavaYa - Encargos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}