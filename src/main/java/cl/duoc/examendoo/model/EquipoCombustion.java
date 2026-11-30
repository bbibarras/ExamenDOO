package cl.duoc.examendoo.model;

import java.util.List;

/**
 * Equipo a combustión.
 * <p>
 * Tarifa final: si tipoCombustible es Diésel, recargo del 20% sobre la tarifa base;
 * en otro combustible (Gasolina o Mezcla), recargo del 10% por mantención de motor.
 */
public class EquipoCombustion extends Equipo {

    public static final String TIPO = "Combustión";
    public static final String GASOLINA = "Gasolina";
    public static final String DIESEL = "Diésel";
    public static final String MEZCLA = "Mezcla";
    public static final List<String> COMBUSTIBLES = List.of(GASOLINA, DIESEL, MEZCLA);

    private static final double CAPACIDAD_MAX = 50.0;
    private static final double RECARGO_DIESEL = 0.20;
    private static final double RECARGO_OTRO = 0.10;

    private String tipoCombustible;
    private double capacidadEstanqueLitros;

    public EquipoCombustion(String codigo, String nombre, String marca, double tarifaBaseDiaria,
                            String tipoCombustible, double capacidadEstanqueLitros) {
        super(codigo, nombre, marca, tarifaBaseDiaria);
        setTipoCombustible(tipoCombustible);
        setCapacidadEstanqueLitros(capacidadEstanqueLitros);
    }

    public String getTipoCombustible() {
        return tipoCombustible;
    }

    /** Acepta solo Gasolina, Diésel o Mezcla (sin distinguir mayúsculas ni tilde). */
    public void setTipoCombustible(String tipoCombustible) {
        if (tipoCombustible == null || tipoCombustible.isBlank()) {
            throw new IllegalArgumentException("El tipo de combustible no puede estar vacío.");
        }
        String buscado = tipoCombustible.trim();
        for (String valido : COMBUSTIBLES) {
            if (valido.equalsIgnoreCase(buscado)) {
                this.tipoCombustible = valido;
                return;
            }
        }
        if (buscado.equalsIgnoreCase("Diesel")) {
            this.tipoCombustible = DIESEL;
            return;
        }
        throw new IllegalArgumentException("El combustible debe ser Gasolina, Diésel o Mezcla.");
    }

    public double getCapacidadEstanqueLitros() {
        return capacidadEstanqueLitros;
    }

    public void setCapacidadEstanqueLitros(double capacidadEstanqueLitros) {
        if (!(capacidadEstanqueLitros > 0.0) || capacidadEstanqueLitros > CAPACIDAD_MAX) {
            throw new IllegalArgumentException("La capacidad del estanque debe ser mayor que 0 y hasta 50 L.");
        }
        this.capacidadEstanqueLitros = capacidadEstanqueLitros;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifaFinal() {
        double recargo = DIESEL.equals(tipoCombustible) ? RECARGO_DIESEL : RECARGO_OTRO;
        return getTarifaBaseDiaria() * (1 + recargo);
    }
}
