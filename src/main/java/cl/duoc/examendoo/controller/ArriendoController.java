package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.RegistroArriendo;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Controlador de la vista secundaria "Arrendar equipo".
 * Recibe el equipo desde el controlador principal y le devuelve el RegistroArriendo
 * confirmado (o null si el usuario cancela) mediante getResultado().
 */
public class ArriendoController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Label lblEquipo;
    @FXML private Label lblTarifa;
    @FXML private TextField txtRut;
    @FXML private TextField txtDias;
    @FXML private Label lblMensaje;

    private Equipo equipo;
    private RegistroArriendo resultado;

    /** Recibe los datos del controlador principal. */
    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
        lblEquipo.setText(equipo.getNombre() + " (" + equipo.getCodigo() + ") — " + equipo.getTipo());
        lblTarifa.setText("Tarifa diaria final: " + pesos(equipo.calcularTarifaFinal()));
    }

    /** @return el arriendo confirmado, o null si se canceló. */
    public RegistroArriendo getResultado() {
        return resultado;
    }

    @FXML
    private void initialize() {
        mostrarInfo("Ingresa el RUT del cliente y los días de arriendo (1 a 60).");
    }

    @FXML
    private void onCotizar() {
        RegistroArriendo registro = crearRegistro();
        if (registro != null) {
            mostrarInfo(textoTotal(registro));
        }
    }

    @FXML
    private void onConfirmar() {
        RegistroArriendo registro = crearRegistro();
        if (registro != null) {
            resultado = registro;
            cerrar();
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private RegistroArriendo crearRegistro() {
        int dias;
        try {
            dias = Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException e) {
            mostrarError("Días: debe ser un número entero entre 1 y 60.");
            return null;
        }
        try {
            return new RegistroArriendo(equipo, txtRut.getText(), dias);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return null;
        }
    }

    private String textoTotal(RegistroArriendo r) {
        double total = r.calcularTotal(RegistroArriendo.DESCUENTO_POR_DEFECTO);
        String texto = "Total a pagar: " + pesos(total);
        if (r.getDiasArriendo() >= RegistroArriendo.DIAS_PARA_DESCUENTO) {
            texto += " (incluye " + (int) RegistroArriendo.DESCUENTO_POR_DEFECTO + "% de descuento)";
        }
        return texto;
    }

    private void cerrar() {
        ((Stage) lblMensaje.getScene().getWindow()).close();
    }

    private String pesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarInfo(String mensaje) {
        mostrar(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrar(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrar(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
