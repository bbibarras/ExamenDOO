package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.ResumenEquipos;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import static cl.duoc.examendoo.controller.Formato.describir;
import static cl.duoc.examendoo.controller.Formato.pesos;

/**
 * Vista 3 (secundaria): indicadores del inventario y ranking de equipos más arrendados.
 * No accede a datos: recibe del controlador principal el ResumenEquipos ya calculado.
 */
public class ResumenController {

    private final ObservableList<Equipo> ranking = FXCollections.observableArrayList();

    @FXML private Label lblTotalEquipos;
    @FXML private Label lblTotalArriendos;
    @FXML private Label lblMasArrendado;
    @FXML private Label lblElectricos;
    @FXML private Label lblCombustion;
    @FXML private Label lblTarifaPromedio;

    @FXML private TableView<Equipo> tablaRanking;
    @FXML private TableColumn<Equipo, String> colPuesto;
    @FXML private TableColumn<Equipo, String> colRkNombre;
    @FXML private TableColumn<Equipo, String> colRkTipo;
    @FXML private TableColumn<Equipo, Integer> colRkVeces;
    @FXML private Button btnCerrar;

    @FXML
    private void initialize() {
        colPuesto.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(ranking.indexOf(c.getValue()) + 1)));
        colRkNombre.setCellValueFactory(c -> new SimpleStringProperty(describir(c.getValue())));
        colRkTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colRkVeces.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVecesArrendado()));
        tablaRanking.setPlaceholder(new Label("Aún no hay arriendos registrados."));
        tablaRanking.setItems(ranking);
    }

    /** Recibe los indicadores desde el controlador principal y actualiza la vista. */
    public void setResumen(ResumenEquipos resumen) {
        lblTotalEquipos.setText(String.valueOf(resumen.getTotalEquipos()));
        lblTotalArriendos.setText(String.valueOf(resumen.getTotalArriendos()));
        lblMasArrendado.setText(resumen.getMasArrendado() == null ? "—" : resumen.getMasArrendado().getNombre());
        lblElectricos.setText(String.valueOf(resumen.getEquiposElectricos()));
        lblCombustion.setText(String.valueOf(resumen.getEquiposCombustion()));
        lblTarifaPromedio.setText(resumen.getTotalEquipos() == 0 ? "—" : pesos(resumen.getTarifaFinalPromedio()));
        ranking.setAll(resumen.getRanking());
    }

    @FXML
    private void onCerrar() {
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }
}
