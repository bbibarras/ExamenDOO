package cl.duoc.examendoo.dao;

/** Contrato de acceso a datos de los arriendos. */
public interface ArriendoDAO {

    /** Guarda un arriendo nuevo; el id lo genera la base de datos. */
    void insertar(RegistroArriendo arriendo) throws PersistenciaException;
}
