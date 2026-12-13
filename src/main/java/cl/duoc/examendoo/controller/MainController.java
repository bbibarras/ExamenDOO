package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.dao.PersistenciaException;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.RegistroArriendo;
import cl.duoc.examendoo.repository.EquipoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

import static cl.duoc.examendoo.controller.Formato.LOCALE_CL;
import static cl.duoc.examendoo.controller.Formato.describir;
import static cl.duoc.examendoo.controller.Formato.pesos;

/**
 * Vista 1 (principal): inventario de equipos con búsqueda en vivo y tabla.
 * Desde aquí se abren las vistas secundarias (formulario y resumen).
 * Solo interactúa con el EquipoRepository.
 */
public class MainController {

    private static final String VISTA_FORMULARIO = "/cl/duoc/examendoo/view/formulario-view.fxml";
    private static final String VISTA_ARRIENDO = "/cl/duoc/examendoo/view/arriendo-view.fxml";
    private static final String VISTA_RESUMEN = "/cl/duoc/examendoo/view/resumen-view.fxml";

    private final EquipoRepository repositorio;

    /** Colección observable que respalda la tabla; el filtro y el orden se aplican encima. */
    private final ObservableList<Equipo> datos = FXCollections.observableArrayList();
    private FilteredList<Equipo> filtrados;

    public MainController(EquipoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnArrendar;
    @FXML private Button btnResumen;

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

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colTarifaBase.setCellValueFactory(c ->
                new SimpleStringProperty(pesos(c.getValue().getTarifaBaseDiaria())));
        colTarifaFinal.setCellValueFactory(c ->
                new SimpleStringProperty(pesos(c.getValue().calcularTarifaFinal())));
        colVeces.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVecesArrendado()));
        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        // Tabla: ObservableList -> FilteredList (búsqueda en vivo) -> SortedList (orden por columnas)
        filtrados = new FilteredList<>(datos, e -> true);
        txtBuscar.textProperty().addListener((obs, anterior, actual) ->
                filtrados.setPredicate(equipo -> coincide(equipo, actual)));
        SortedList<Equipo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        // Editar y Eliminar solo tienen sentido con una fila seleccionada.
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnArrendar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        // Doble clic sobre una fila = editar.
        tabla.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tabla.getSelectionModel().getSelectedItem() != null) {
                onEditar();
            }
        });

        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + describir(seleccionado) + "?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText(null);
        confirmacion.initOwner(tabla.getScene().getWindow());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getId());
            refrescarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onArrendar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para arrendar.");
            return;
        }
        abrirArriendo(seleccionado);
    }

    @FXML
    private void onVerResumen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_RESUMEN));
            Parent raiz = loader.load();
            ResumenController resumen = loader.getController();
            // Transferencia de datos al controlador de la vista secundaria.
            resumen.setResumen(repositorio.obtenerResumen());
            abrirModal(raiz, "Resumen del inventario");
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de resumen: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- vistas secundarias

    /**
     * Abre el formulario como ventana modal. Si equipo es null el formulario registra uno nuevo;
     * si no, lo edita. Al cerrarse, recoge el resultado desde el controlador del formulario.
     */
    private void abrirFormulario(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            loader.setControllerFactory(clase -> new FormularioController(repositorio));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.setEquipo(equipo);   // datos hacia el formulario

            abrirModal(raiz, equipo == null ? "Nuevo equipo" : "Editar equipo");

            Equipo guardado = formulario.getResultado();   // datos de vuelta al controlador principal
            if (guardado != null) {
                refrescarTabla();
                mostrarExito(describir(guardado)
                        + (equipo == null ? " registrado correctamente." : " actualizado correctamente."));
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Abre el formulario de arriendo para el equipo indicado y, si se registró, informa el total. */
    private void abrirArriendo(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_ARRIENDO));
            loader.setControllerFactory(clase -> new ArriendoController(repositorio));
            Parent raiz = loader.load();
            ArriendoController arriendo = loader.getController();
            arriendo.setEquipo(equipo);   // datos hacia la vista secundaria

            abrirModal(raiz, "Arrendar equipo");

            RegistroArriendo registrado = arriendo.getResultado();   // datos de vuelta
            if (registrado != null) {
                refrescarTabla();
                String folio = registrado.getId() > 0 ? " #" + registrado.getId() : "";
                mostrarExito("Arriendo " + folio + "registrado: "  + describir(equipo) + ", "
                        + registrado.getDiasArriendo() + " día(s), cliente " + registrado.getRutCliente()
                        + ". Total: " + pesos(registrado.calcularTotal(RegistroArriendo.DESCUENTO_POR_DEFECTO))
                        + (registrado.getDiasArriendo() >= RegistroArriendo.DIAS_PARA_DESCUENTO
                        ? " (con descuento)." : "."));
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de arriendo: " + e.getMessage());
        }
    }

    private void abrirModal(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        ventana.setResizable(false);
        ventana.showAndWait();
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

    /** Lee los equipos desde la base de datos (vía repositorio) y los muestra en la tabla. */
    private void cargarTabla() {
        try {
            repositorio.cargar();
            refrescarTabla();
        } catch (PersistenciaException e) {
            datos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void refrescarTabla() {
        datos.setAll(repositorio.listar());
        tabla.refresh();   // las veces arrendado cambian dentro del mismo objeto
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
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