package cl.duoc.examendoo.repository;

import cl.duoc.examendoo.dao.EquipoDAO;
import cl.duoc.examendoo.dao.PersistenciaException;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.EquipoCombustion;
import cl.duoc.examendoo.model.EquipoElectrico;
import cl.duoc.examendoo.model.RegistroArriendo;
import cl.duoc.examendoo.model.ResumenEquipos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;

/**
 * Repository: centraliza las operaciones sobre la colección de equipos.
 * Trabaja contra la interfaz EquipoDAO (le llega inyectada), de modo que no conoce
 * la base de datos concreta. Los controladores solo hablan con esta clase.
 * <p>
 * Mantiene en memoria la copia de los equipos leídos desde la base de datos y la
 * sincroniza con cada operación de escritura que el DAO confirma.
 */
public class EquipoRepository {

    private static final int TAM_RANKING = 5;

    private final EquipoDAO dao;
    private final List<Equipo> equipos = new ArrayList<>();

    public EquipoRepository(EquipoDAO dao) {
        this.dao = dao;
    }

    /** Lee todos los equipos desde la base de datos y reemplaza la colección. */
    public List<Equipo> cargar() throws PersistenciaException {
        List<Equipo> leidos = dao.obtenerTodos();
        equipos.clear();
        equipos.addAll(leidos);
        return listar();
    }

    /** @return copia de solo lectura de los equipos cargados. */
    public List<Equipo> listar() {
        return List.copyOf(equipos);
    }

    public void registrar(Equipo equipo) throws PersistenciaException {
        dao.insertar(equipo);
        equipos.add(equipo);
    }

    public void actualizar(Equipo equipo) throws PersistenciaException {
        dao.actualizar(equipo);
        ListIterator<Equipo> it = equipos.listIterator();
        while (it.hasNext()) {
            if (it.next().getId() == equipo.getId()) {
                it.set(equipo);
                return;
            }
        }
        equipos.add(equipo);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
        equipos.removeIf(e -> e.getId() == id);
    }

    /**
     * Registra un arriendo del equipo. Valida RUT y días (IllegalArgumentException), lo guarda
     * mediante el DAO y suma uno a las veces arrendado del equipo en la colección.
     */
    public RegistroArriendo arrendar(Equipo equipo, String rutCliente, int dias) throws PersistenciaException {
        RegistroArriendo arriendo = new RegistroArriendo(equipo, rutCliente, dias);
        dao.registrarArriendo(arriendo);
        equipo.setVecesArrendado(equipo.getVecesArrendado() + 1);
        return arriendo;
    }

    /** Calcula los indicadores del inventario recorriendo la colección. */
    public ResumenEquipos obtenerResumen() {
        int arriendos = 0;
        int electricos = 0;
        int combustion = 0;
        double sumaTarifas = 0;
        Equipo masArrendado = null;

        for (Equipo equipo : equipos) {
            arriendos += equipo.getVecesArrendado();
            sumaTarifas += equipo.calcularTarifaFinal();
            if (equipo instanceof EquipoElectrico) {
                electricos++;
            } else if (equipo instanceof EquipoCombustion) {
                combustion++;
            }
            if (equipo.getVecesArrendado() > 0
                    && (masArrendado == null || equipo.getVecesArrendado() > masArrendado.getVecesArrendado())) {
                masArrendado = equipo;
            }
        }

        List<Equipo> ranking = equipos.stream()
                .filter(e -> e.getVecesArrendado() > 0)
                .sorted(Comparator.comparingInt(Equipo::getVecesArrendado).reversed())
                .limit(TAM_RANKING)
                .toList();
        double promedio = equipos.isEmpty() ? 0 : sumaTarifas / equipos.size();

        return new ResumenEquipos(equipos.size(), arriendos, masArrendado,
                electricos, combustion, promedio, ranking);
    }
}