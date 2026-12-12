package cl.duoc.examendoo;

import cl.duoc.examendoo.controller.MainController;
import cl.duoc.examendoo.dao.EquipoDAO;
import cl.duoc.examendoo.dao.EquipoDAOMySQL;
import cl.duoc.examendoo.repository.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


/**
 * Carga la ventana principal definida en main-view.fxml.
 * Aquí se ensamblan las piezas: DAO concreto -> Repository -> controlador.
 * Las vistas secundarias (formulario y resumen) las abre el MainController.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EquipoDAO equipoDAO = new EquipoDAOMySQL();
        EquipoRepository repositorio = new EquipoRepository(equipoDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/examendoo/view/main-view.fxml"));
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
