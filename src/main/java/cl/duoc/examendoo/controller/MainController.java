package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.dao.EquipoRepository;
import cl.duoc.examendoo.dao.PersistenciaException;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.EquipoCombustion;
import cl.duoc.examendoo.model.EquipoElectrico;
import cl.duoc.examendoo.model.RegistroArriendo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla, arriendo y área de mensajes.
 * Accede a los datos únicamente a través de EquipoRepository.
 */
public class MainController {

    private final EquipoRepository repositorio;

    /** Colección observable que respalda la tabla; el filtro y el orden se aplican encima. */
    private final ObservableList<Equipo> datos = FXCollections.observableArrayList();
    private FilteredList<Equipo> filtrados;

    public MainController(EquipoRepository repositorio) {
        this.repositorio = repositorio;
    }

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtTarifaBase;
    @FXML private TextField txtPotencia;
    @FXML private CheckBox chkSeguroActivo;
    @FXML private ComboBox<String> cbCombustible;
    @FXML private TextField txtEstanque;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;

    @FXML private TableView<Equipo> tabla;
    @FXML private TableColumn<Equipo, Integer> colId;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colNombre;
    @FXML private TableColumn<Equipo, String> colMarca;
    @FXML private TableColumn<Equipo, String> colTarifaBase;
    @FXML private TableColumn<Equipo, String> colTarifaFinal;
    @FXML private TableColumn<Equipo, Integer> colVeces;

    @FXML private Label lblMensaje;

    /** Equipo que se está editando; null cuando el formulario registra uno nuevo. */
    private Equipo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(EquipoElectrico.TIPO, EquipoCombustion.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbCombustible.setItems(FXCollections.observableArrayList(EquipoCombustion.COMBUSTIBLES));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colTarifaBase.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue().getTarifaBaseDiaria())));
        colTarifaFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue().calcularTarifaFinal())));
        colVeces.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVecesArrendado()));
        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        // Tabla: ObservableList -> FilteredList (búsqueda en vivo) -> SortedList (orden por columnas)
        filtrados = new FilteredList<>(datos, e -> true);
        txtBuscar.textProperty().addListener((obs, anterior, actual) ->
                filtrados.setPredicate(equipo -> coincide(equipo, actual)));
        SortedList<Equipo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Equipo equipo;
        try {
            equipo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repositorio.agregar(equipo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " registrado correctamente.");
            } else {
                equipo.setId(enEdicion.getId());
                equipo.setVecesArrendado(enEdicion.getVecesArrendado());
                repositorio.actualizar(equipo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtNombre.setText(seleccionado.getNombre());
        txtMarca.setText(seleccionado.getMarca());
        txtTarifaBase.setText(String.valueOf((long) seleccionado.getTarifaBaseDiaria()));
        if (seleccionado instanceof EquipoElectrico el) {
            txtPotencia.setText(String.valueOf(el.getPotenciaWatts()));
            chkSeguroActivo.setSelected(el.isSeguroActivo());
        } else if (seleccionado instanceof EquipoCombustion co) {
            cbCombustible.setValue(co.getTipoCombustible());
            txtEstanque.setText(String.valueOf(co.getCapacidadEstanqueLitros()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Abre la vista secundaria de arriendo, le entrega el equipo y recibe el arriendo confirmado. */
    @FXML
    private void onArrendar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para arrendar.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/toolrent/view/arriendo-view.fxml"));
            Parent raiz = loader.load();
            ArriendoController secundario = loader.getController();
            secundario.setEquipo(seleccionado);

            Stage ventana = new Stage();
            ventana.setTitle("Arrendar equipo");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            RegistroArriendo registro = secundario.getResultado();
            if (registro == null) {
                mostrarInfo("Arriendo cancelado.");
                return;
            }
            repositorio.registrarArriendo(registro);
            cargarTabla();
            mostrarExito("Arriendo registrado: " + describir(seleccionado) + ", " + registro.getDiasArriendo()
                    + " días, cliente " + registro.getRutCliente() + ". Total: "
                    + formatearPesos(registro.calcularTotal(RegistroArriendo.DESCUENTO_POR_DEFECTO)) + ".");
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de arriendo: " + e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Búsqueda en vivo por código, nombre, marca o tipo. */
    private boolean coincide(Equipo equipo, String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return true;
        }
        String buscado = criterio.trim().toLowerCase(LOCALE_CL);
        return equipo.getCodigo().toLowerCase(LOCALE_CL).contains(buscado)
                || equipo.getNombre().toLowerCase(LOCALE_CL).contains(buscado)
                || equipo.getMarca().toLowerCase(LOCALE_CL).contains(buscado)
                || equipo.getTipo().toLowerCase(LOCALE_CL).contains(buscado);
    }

    /** Recarga el repositorio desde la base de datos y actualiza la colección observable de la tabla. */
    private void cargarTabla() {
        try {
            repositorio.cargar();
            datos.setAll(repositorio.obtenerTodos());
        } catch (PersistenciaException e) {
            datos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Equipo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        double tarifa = leerDecimal(txtTarifaBase.getText(), "Tarifa base: debe ser un número.");

        if (EquipoElectrico.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia.getText(), "Potencia: debe ser un número entero.");
            return new EquipoElectrico(codigo, nombre, marca, tarifa, potencia, chkSeguroActivo.isSelected());
        }
        double estanque = leerDecimal(txtEstanque.getText(), "Estanque: debe ser un número.");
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
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean electrico = EquipoElectrico.TIPO.equals(cbTipo.getValue());
        boolean combustion = EquipoCombustion.TIPO.equals(cbTipo.getValue());
        txtPotencia.setDisable(!electrico);
        chkSeguroActivo.setDisable(!electrico);
        cbCombustible.setDisable(!combustion);
        txtEstanque.setDisable(!combustion);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtTarifaBase.clear();
        txtPotencia.clear();
        chkSeguroActivo.setSelected(false);
        cbCombustible.setValue(null);
        txtEstanque.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Equipo equipo) {
        return equipo.getNombre() + " (" + equipo.getCodigo() + ")";
    }

    private String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
