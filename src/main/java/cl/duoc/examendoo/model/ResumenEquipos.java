package cl.duoc.examendoo.model;

import java.util.List;

/**
 * Indicadores generales del inventario. Lo calcula el repositorio y lo recibe
 * el controlador de la vista de resumen.
 */
public class ResumenEquipos {

    private final int totalEquipos;
    private final int totalArriendos;
    private final Equipo masArrendado;
    private final int equiposElectricos;
    private final int equiposCombustion;
    private final double tarifaFinalPromedio;
    private final List<Equipo> ranking;

    public ResumenEquipos(int totalEquipos, int totalArriendos, Equipo masArrendado,
                          int equiposElectricos, int equiposCombustion,
                          double tarifaFinalPromedio, List<Equipo> ranking) {
        this.totalEquipos = totalEquipos;
        this.totalArriendos = totalArriendos;
        this.masArrendado = masArrendado;
        this.equiposElectricos = equiposElectricos;
        this.equiposCombustion = equiposCombustion;
        this.tarifaFinalPromedio = tarifaFinalPromedio;
        this.ranking = List.copyOf(ranking);
    }

    public int getTotalEquipos() {
        return totalEquipos;
    }

    public int getTotalArriendos() {
        return totalArriendos;
    }

    /** @return el equipo con más arriendos, o null si aún no hay arriendos. */
    public Equipo getMasArrendado() {
        return masArrendado;
    }

    public int getEquiposElectricos() {
        return equiposElectricos;
    }

    public int getEquiposCombustion() {
        return equiposCombustion;
    }

    public double getTarifaFinalPromedio() {
        return tarifaFinalPromedio;
    }

    /** @return equipos con arriendos, ordenados de mayor a menor. */
    public List<Equipo> getRanking() {
        return ranking;
    }
}