package cl.duoc.examendoo;

import cl.duoc.examendoo.controller.MainController;
import cl.duoc.examendoo.dao.ArriendoDAOMySQL;
import cl.duoc.examendoo.dao.EquipoDAOMySQL;
import cl.duoc.examendoo.dao.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 * Aquí se ensamblan las piezas (DAO concreto -> Repository -> controlador).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EquipoRepository repositorio = new EquipoRepository(new EquipoDAOMySQL(), new ArriendoDAOMySQL());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(clase -> {
            if (clase == MainController.class) {
                return new MainController(repositorio);
            }
            try {
                return clase.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("No se pudo crear el controlador " + clase.getName(), e);
            }
        });
        Scene scene = new Scene(loader.load());
        stage.setTitle("ToolRent — Gestión de equipos y arriendos");
        stage.setScene(scene);
        stage.show();
    }
}
