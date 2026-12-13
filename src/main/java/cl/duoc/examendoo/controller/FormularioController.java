package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.dao.PersistenciaException;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.EquipoCombustion;
import cl.duoc.examendoo.model.EquipoElectrico;
import cl.duoc.examendoo.repository.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Vista 2 (secundaria): formulario para registrar o editar un equipo.
 * Recibe el equipo a editar desde el controlador principal (setEquipo), valida los datos,
 * los guarda mediante el EquipoRepository y deja el resultado disponible (getResultado).
 */
public class FormularioController {

    private final EquipoRepository repositorio;

    /** Equipo que se está editando; null cuando el formulario registra uno nuevo. */
    private Equipo enEdicion;

    /** Equipo guardado; null si el usuario cancela o cierra sin guardar. */
    private Equipo resultado;

    public FormularioController(EquipoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtTarifaBase;
    @FXML private TextField txtPotencia;
    @FXML private CheckBox chkSeguroActivo;
    @FXML private ComboBox<String> cbCombustible;
    @FXML private TextField txtEstanque;
    @FXML private VBox seccionElectrico;
    @FXML private VBox seccionCombustion;
    @FXML private Label lblAyudaTipo;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnLimpiar;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(EquipoElectrico.TIPO, EquipoCombustion.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbCombustible.setItems(FXCollections.observableArrayList(EquipoCombustion.COMBUSTIBLES));
        lblError.setText("");
        actualizarCamposPorTipo();
    }

    // ---------------------------------------------------------------- datos desde / hacia el controlador principal

    /** Recibe el equipo a editar (o null para registrar uno nuevo) y prepara el formulario. */
    public void setEquipo(Equipo equipo) {
        enEdicion = equipo;
        if (equipo == null) {
            lblTitulo.setText("Nuevo equipo");
            btnGuardar.setText("Registrar");
            return;
        }
        lblTitulo.setText("Editar equipo");
        btnGuardar.setText("Guardar cambios");
        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);   // el tipo no se puede cambiar al editar
        txtCodigo.setText(equipo.getCodigo());
        txtNombre.setText(equipo.getNombre());
        txtMarca.setText(equipo.getMarca());
        txtTarifaBase.setText(String.valueOf((long) equipo.getTarifaBaseDiaria()));
        if (equipo instanceof EquipoElectrico el) {
            txtPotencia.setText(String.valueOf(el.getPotenciaWatts()));
            chkSeguroActivo.setSelected(el.isSeguroActivo());
        } else if (equipo instanceof EquipoCombustion co) {
            cbCombustible.setValue(co.getTipoCombustible());
            txtEstanque.setText(String.valueOf(co.getCapacidadEstanqueLitros()));
        }
    }

    /** @return el equipo guardado, o null si no se guardó nada. */
    public Equipo getResultado() {
        return resultado;
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        Equipo equipo;
        try {
            equipo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repositorio.registrar(equipo);
            } else {
                equipo.setId(enEdicion.getId());
                equipo.setVecesArrendado(enEdicion.getVecesArrendado());
                repositorio.actualizar(equipo);
            }
            resultado = equipo;
            cerrar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    /** Vacía los campos del formulario. Al editar se conserva el tipo, que no se puede cambiar. */
    @FXML
    private void onLimpiar() {
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtTarifaBase.clear();
        txtPotencia.clear();
        chkSeguroActivo.setSelected(false);
        cbCombustible.setValue(null);
        txtEstanque.clear();
        if (enEdicion == null) {
            cbTipo.setValue(null);
        }
        lblError.setText("");
        txtCodigo.requestFocus();
    }

    // ---------------------------------------------------------------- validación y apoyo

    private Equipo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        }
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String nombre = txtNombre.getText();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        String marca = txtMarca.getText();
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        if (txtTarifaBase.getText() == null || txtTarifaBase.getText().isBlank()) {
            throw new IllegalArgumentException("La tarifa base no puede estar vacía.");
        }
        double tarifa = leerDecimal(txtTarifaBase.getText(), "Tarifa base: debe ser un número (ej: 15000).");

        if (EquipoElectrico.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia.getText(), "Potencia: debe ser un número entero de watts (100 a 15000).");
            return new EquipoElectrico(codigo, nombre, marca, tarifa, potencia, chkSeguroActivo.isSelected());
        }
        if (cbCombustible.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de combustible.");
        }
        double estanque = leerDecimal(txtEstanque.getText(), "Estanque: debe ser un número en litros (ej: 1.5).");
        return new EquipoCombustion(codigo, nombre, marca, tarifa, cbCombustible.getValue(), estanque);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        String limpio = texto.trim();
        // Si el número tiene puntos de miles (ej: 15.000), se quitan; si no, la coma decimal pasa a punto.
        if (limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            limpio = limpio.replace(".", "");
        } else {
            limpio = limpio.replace(',', '.');
        }
        try {
            double valor = Double.parseDouble(limpio);
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Muestra solo la sección que corresponde al tipo elegido. */
    private void actualizarCamposPorTipo() {
        boolean electrico = EquipoElectrico.TIPO.equals(cbTipo.getValue());
        boolean combustion = EquipoCombustion.TIPO.equals(cbTipo.getValue());
        seccionElectrico.setVisible(electrico);
        seccionElectrico.setManaged(electrico);
        seccionCombustion.setVisible(combustion);
        seccionCombustion.setManaged(combustion);
        lblAyudaTipo.setVisible(!electrico && !combustion);
        lblAyudaTipo.setManaged(!electrico && !combustion);
        if (cbTipo.getScene() != null) {
            cbTipo.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
