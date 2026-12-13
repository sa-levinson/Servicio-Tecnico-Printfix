package cl.duoc.printfix;

import cl.duoc.printfix.controller.MainController;
import cl.duoc.printfix.dao.OrdenDAO;
import cl.duoc.printfix.dao.OrdenDAOMySQL;
import cl.duoc.printfix.repository.OrdenRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 * <p>
 * Aquí se arma la aplicación: se crea la implementación concreta del DAO, se le entrega
 * al Repository y el Repository se le entrega al controlador. Así el controlador solo
 * conoce al Repository, y el Repository solo conoce la interfaz OrdenDAO.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // =====================================================================
        // EP3: implementación concreta del DAO (cambiar aquí si se usa otro motor).
        // =====================================================================
        OrdenDAO dao = new OrdenDAOMySQL();
        OrdenRepository repositorio = new OrdenRepository(dao);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repositorio));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Servicio Técnico PrintFix — Registro de órdenes");
        stage.setScene(scene);
        stage.show();
    }
}
