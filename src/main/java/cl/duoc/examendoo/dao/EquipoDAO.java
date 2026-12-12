package cl.duoc.examendoo.dao;

import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.RegistroArriendo;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * Si una operación no puede completarse, lanza PersistenciaException con un mensaje claro.
 */
public interface EquipoDAO {

    /** @return todos los equipos, cada uno como EquipoElectrico o EquipoCombustion. */
    List<Equipo> obtenerTodos() throws PersistenciaException;

    /** Guarda un equipo nuevo; el id lo genera la base de datos. */
    void insertar(Equipo equipo) throws PersistenciaException;

    /** Modifica todos los datos del equipo que tiene el mismo id. */
    void actualizar(Equipo equipo) throws PersistenciaException;

    /** Elimina el equipo con el id indicado. */
    void eliminar(int id) throws PersistenciaException;

    /** Guarda un arriendo del equipo indicado; el id lo genera la base de datos. */
    void registrarArriendo(RegistroArriendo arriendo) throws PersistenciaException;
}
