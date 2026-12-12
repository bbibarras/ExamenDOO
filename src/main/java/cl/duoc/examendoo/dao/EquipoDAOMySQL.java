package cl.duoc.examendoo.dao;

import cl.duoc.examendoo.conexion.ConexionBD;
import cl.duoc.examendoo.model.Equipo;
import cl.duoc.examendoo.model.EquipoCombustion;
import cl.duoc.examendoo.model.EquipoElectrico;
import cl.duoc.examendoo.model.RegistroArriendo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL. El equipo se reparte en tres tablas (equipo, equipo_electrico y
 * equipo_combustion); veces_arrendado se calcula contando los arriendos.
 */
public class EquipoDAOMySQL implements EquipoDAO {

    private static final int TIPO_ELECTRICO = 1;
    private static final int TIPO_COMBUSTION = 2;

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT e.id, e.id_tipo, e.codigo, e.nombre, e.marca, e.tarifa_base_diaria, "
                + "(SELECT COUNT(*) FROM arriendo a WHERE a.id_equipo = e.id) AS veces_arrendado, "
                + "el.potencia_watts, el.seguro_activo, "
                + "c.nombre AS combustible, ec.capacidad_estanque_litros "
                + "FROM equipo e "
                + "LEFT JOIN equipo_electrico el ON el.id_equipo = e.id "
                + "LEFT JOIN equipo_combustion ec ON ec.id_equipo = e.id "
                + "LEFT JOIN combustible c ON c.id_combustible = ec.id_combustible "
                + "ORDER BY e.id";

        List<Equipo> equipos = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int tipo = rs.getInt("id_tipo");
                Equipo equipo;
                if (tipo == TIPO_ELECTRICO) {
                    equipo = new EquipoElectrico(
                            rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                            rs.getDouble("tarifa_base_diaria"),
                            rs.getInt("potencia_watts"), rs.getBoolean("seguro_activo"));
                } else if (tipo == TIPO_COMBUSTION) {
                    equipo = new EquipoCombustion(
                            rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                            rs.getDouble("tarifa_base_diaria"),
                            rs.getString("combustible"), rs.getDouble("capacidad_estanque_litros"));
                } else {
                    throw new PersistenciaException("Tipo de equipo desconocido: " + tipo);
                }
                equipo.setVecesArrendado(rs.getInt("veces_arrendado"));
                equipo.setId(rs.getInt("id"));
                equipos.add(equipo);
            }
            return equipos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los equipos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        String sqlEquipo = "INSERT INTO equipo (id_tipo, codigo, nombre, marca, tarifa_base_diaria) "
                + "VALUES (?, ?, ?, ?, ?)";
        Connection cn = null;
        try {
            cn = ConexionBD.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(sqlEquipo, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idTipo(equipo));
                ps.setString(2, equipo.getCodigo());
                ps.setString(3, equipo.getNombre());
                ps.setString(4, equipo.getMarca());
                ps.setDouble(5, equipo.getTarifaBaseDiaria());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se insertó el equipo.");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new PersistenciaException("La base de datos no entregó el id del equipo.");
                    }
                    equipo.setId(claves.getInt(1));
                }
            }
            escribirDetalle(cn, equipo, true);
            cn.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            revertir(cn);
            equipo.setId(0);
            throw new PersistenciaException("No fue posible insertar el equipo: el código "
                    + equipo.getCodigo() + " ya existe.", e);
        } catch (SQLException | PersistenciaException e) {
            revertir(cn);
            equipo.setId(0);
            if (e instanceof PersistenciaException pe) {
                throw pe;
            }
            throw new PersistenciaException("No fue posible insertar el equipo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(cn);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        if (equipo.getId() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE equipo SET codigo=?, nombre=?, marca=?, tarifa_base_diaria=? WHERE id=?";
        Connection cn = null;
        try {
            cn = ConexionBD.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, equipo.getCodigo());
                ps.setString(2, equipo.getNombre());
                ps.setString(3, equipo.getMarca());
                ps.setDouble(4, equipo.getTarifaBaseDiaria());
                ps.setInt(5, equipo.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No existe un equipo con id " + equipo.getId() + ".");
                }
            }
            escribirDetalle(cn, equipo, false);
            cn.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            revertir(cn);
            throw new PersistenciaException("No fue posible actualizar el equipo: el código "
                    + equipo.getCodigo() + " ya existe.", e);
        } catch (SQLException | PersistenciaException e) {
            revertir(cn);
            if (e instanceof PersistenciaException pe) {
                throw pe;
            }
            throw new PersistenciaException("No fue posible actualizar el equipo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(cn);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM equipo WHERE id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un equipo con id " + id + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se puede eliminar el equipo: tiene arriendos registrados.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void registrarArriendo(RegistroArriendo arriendo) throws PersistenciaException {
        // OJO: nombres de columnas de la tabla arriendo (rut_cliente, dias_arriendo) supuestos;
        // ajústalos si en tu script SQL se llaman distinto.
        String sql = "INSERT INTO arriendo (id_equipo, rut_cliente, dias_arriendo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, arriendo.getEquipo().getId());
            ps.setString(2, arriendo.getRutCliente());
            ps.setInt(3, arriendo.getDiasArriendo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se registró el arriendo.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    arriendo.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el arriendo: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    private int idTipo(Equipo equipo) throws PersistenciaException {
        if (equipo instanceof EquipoElectrico) {
            return TIPO_ELECTRICO;
        }
        if (equipo instanceof EquipoCombustion) {
            return TIPO_COMBUSTION;
        }
        throw new PersistenciaException("Tipo de equipo no soportado.");
    }

    /** Inserta o actualiza la fila de la tabla propia del tipo de equipo. */
    private void escribirDetalle(Connection cn, Equipo equipo, boolean nuevo)
            throws SQLException, PersistenciaException {
        if (equipo instanceof EquipoElectrico el) {
            String sql = nuevo
                    ? "INSERT INTO equipo_electrico (potencia_watts, seguro_activo, id_equipo) VALUES (?, ?, ?)"
                    : "UPDATE equipo_electrico SET potencia_watts=?, seguro_activo=? WHERE id_equipo=?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, el.getPotenciaWatts());
                ps.setBoolean(2, el.isSeguroActivo());
                ps.setInt(3, el.getId());
                verificarUnaFila(ps.executeUpdate());
            }
        } else if (equipo instanceof EquipoCombustion co) {
            String sql = nuevo
                    ? "INSERT INTO equipo_combustion (id_combustible, capacidad_estanque_litros, id_equipo) "
                    + "VALUES ((SELECT id_combustible FROM combustible WHERE nombre = ?), ?, ?)"
                    : "UPDATE equipo_combustion SET id_combustible = "
                    + "(SELECT id_combustible FROM combustible WHERE nombre = ?), "
                    + "capacidad_estanque_litros=? WHERE id_equipo=?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, co.getTipoCombustible());
                ps.setDouble(2, co.getCapacidadEstanqueLitros());
                ps.setInt(3, co.getId());
                verificarUnaFila(ps.executeUpdate());
            }
        } else {
            throw new PersistenciaException("Tipo de equipo no soportado.");
        }
    }

    private void verificarUnaFila(int filas) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se guardaron los datos propios del tipo de equipo.");
        }
    }

    private void revertir(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException e) {
                System.err.println("No fue posible revertir la transacción: " + e.getMessage());
            }
        }
    }
}