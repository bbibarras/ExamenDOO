package cl.duoc.examendoo.model;

public class EquipoElectrico extends Equipo implements Asegurable {

    public static final String TIPO = "Eléctrico";
    private static final int POTENCIA_MIN = 100;
    private static final int POTENCIA_MAX = 15000;
    private static final int UMBRAL_POTENCIA = 2000;
    private static final double RECARGO_POTENCIA = 0.15;
    private static final double COSTO_SEGURO = 4500;

    private int potenciaWatts;
    private boolean seguroActivo;

    public EquipoElectrico(String codigo, String nombre, String marca, double tarifaBaseDiaria,
                           int potenciaWatts, boolean seguroActivo) {
        super(codigo, nombre, marca, tarifaBaseDiaria);
        setPotenciaWatts(potenciaWatts);
        this.seguroActivo = seguroActivo;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts < POTENCIA_MIN || potenciaWatts > POTENCIA_MAX) {
            throw new IllegalArgumentException("La potencia debe estar entre 100 y 15000 W.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    @Override
    public boolean isSeguroActivo() {
        return seguroActivo;
    }

    @Override
    public void setSeguroActivo(boolean seguroActivo) {
        this.seguroActivo = seguroActivo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifaFinal() {
        double tarifa = getTarifaBaseDiaria();
        if (potenciaWatts > UMBRAL_POTENCIA) {
            tarifa += getTarifaBaseDiaria() * RECARGO_POTENCIA;
        }
        if (seguroActivo) {
            tarifa += COSTO_SEGURO;
        }
        return tarifa;
    }
}
