package cl.duoc.examendoo.model;


public class RegistroArriendo {

    public static final int DIAS_MIN = 1;
    public static final int DIAS_MAX = 60;
    public static final int DIAS_PARA_DESCUENTO = 7;
    /** Descuento (%) que usa la aplicación en arriendos de 7 días o más. */
    public static final double DESCUENTO_POR_DEFECTO = 10.0;

    private int id;
    private final Equipo equipo;
    private String rutCliente;
    private int diasArriendo;

    public RegistroArriendo(Equipo equipo, String rutCliente, int diasArriendo) {
        if (equipo == null) {
            throw new IllegalArgumentException("Debe indicar el equipo a arrendar.");
        }
        this.equipo = equipo;
        setRutCliente(rutCliente);
        setDiasArriendo(diasArriendo);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    /** Valida formato chileno (ej. 12.345.678-5 o 12345678-5) y dígito verificador. */
    public void setRutCliente(String rutCliente) {
        if (rutCliente == null || rutCliente.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }
        String limpio = rutCliente.trim().replace(".", "").replace("-", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}[0-9K]")) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido (ej. 12.345.678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (dvEsperado(cuerpo) != dv) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es válido.");
        }
        this.rutCliente = cuerpo + "-" + dv;
    }

    private static char dvEsperado(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < DIAS_MIN || diasArriendo > DIAS_MAX) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 60.");
        }
        this.diasArriendo = diasArriendo;
    }

    /** @return tarifa final del equipo por los días de arriendo, sin descuento. */
    public double calcularTotal() {
        return equipo.calcularTarifaFinal() * diasArriendo;
    }

    /** @return total con el descuento indicado (0 a 100 %) si el arriendo es de 7 días o más. */
    public double calcularTotal(double descuentoPorcentaje) {
        if (descuentoPorcentaje < 0 || descuentoPorcentaje > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100%.");
        }
        double total = calcularTotal();
        if (diasArriendo >= DIAS_PARA_DESCUENTO) {
            total -= total * descuentoPorcentaje / 100.0;
        }
        return total;
    }
}
