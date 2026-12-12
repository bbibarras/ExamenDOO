package cl.duoc.examendoo.controller;

import cl.duoc.examendoo.model.Equipo;

import java.util.Locale;

/** Utilidades de presentación compartidas por los controladores. */
public final class Formato {

    public static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private Formato() {
    }

    /** @return monto en pesos chilenos, ej: $15.000 */
    public static String pesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    /** @return nombre y código del equipo, ej: Taladro (EL-001) */
    public static String describir(Equipo equipo) {
        return equipo.getNombre() + " (" + equipo.getCodigo() + ")";
    }
}
