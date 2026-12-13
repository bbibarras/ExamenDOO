package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.dao.PersistenciaException;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.RegistroArriendo;
import cl.duoc.examendoo.repository.EquipoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static cl.duoc.examendoo.controller.Formato.describir;
import static cl.duoc.examendoo.controller.Formato.pesos;

/**
 * Vista 4 (secundaria): arriendo de un equipo. Recibe el equipo desde el controlador principal
 * (setEquipo), valida RUT y días, registra el arriendo mediante el EquipoRepository y deja el
 * resultado disponible (getResultado).
 */
public class ArriendoController {

    private final EquipoRepository repositorio;
    private Equipo equipo;
    private RegistroArriendo resultado;

    public ArriendoController(EquipoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML private Label lblEquipo;
    @FXML private Label lblTarifa;
    @FXML private Label lblReglaDescuento;
    @FXML private TextField txtRut;
    @FXML private TextField txtDias;
    @FXML private Label lblError;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelar;

    @FXML
    private void initialize() {
        lblError.setText("");
        lblReglaDescuento.setText("Arriendos de " + RegistroArriendo.DIAS_PARA_DESCUENTO
                + " días o más tienen " + (int) RegistroArriendo.DESCUENTO_POR_DEFECTO + "% de descuento.");
        txtDias.setPromptText(RegistroArriendo.DIAS_MIN + " a " + RegistroArriendo.DIAS_MAX + " días");
    }

    /** Recibe el equipo a arrendar desde el controlador principal. */
    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
        lblEquipo.setText(describir(equipo) + " — " + equipo.getTipo());
        lblTarifa.setText("Tarifa final diaria: " + pesos(equipo.calcularTarifaFinal()));
    }

    /** @return el arriendo registrado, o null si el usuario canceló. */
    public RegistroArriendo getResultado() {
        return resultado;
    }

    @FXML
    private void onConfirmar() {
        String rut = txtRut.getText();
        if (rut == null || rut.isBlank()) {
            lblError.setText("El RUT del cliente no puede estar vacío.");
            return;
        }

        String textoDias = txtDias.getText();
        if (textoDias == null || textoDias.isBlank()) {
            lblError.setText("Los días de arriendo no pueden estar vacíos.");
            return;
        }
        int dias;
        try {
            dias = Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("Días: debe ser un número entero entre "
                    + RegistroArriendo.DIAS_MIN + " y " + RegistroArriendo.DIAS_MAX + ".");
            return;
        }

        try {
            resultado = repositorio.arrendar(equipo, txtRut.getText(), dias);
            cerrar();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());   // RUT o días inválidos
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
