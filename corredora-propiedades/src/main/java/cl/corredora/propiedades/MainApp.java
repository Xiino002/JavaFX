package cl.corredora.propiedades;

import cl.corredora.propiedades.controller.MainController;
import cl.corredora.propiedades.dao.PropiedadDAO;
import cl.corredora.propiedades.dao.PropiedadDAOImpl;
import cl.corredora.propiedades.repository.PropiedadRepository;
import cl.corredora.propiedades.repository.PropiedadRepositoryImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Composición manual de dependencias: DAO -> Repository -> Controller
        PropiedadDAO dao = new PropiedadDAOImpl();
        PropiedadRepository repository = new PropiedadRepositoryImpl(dao);

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/main.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repository));

        Scene scene = new Scene(loader.load());
        stage.setTitle("Corredora de Propiedades");
        stage.setMinWidth(1100);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
