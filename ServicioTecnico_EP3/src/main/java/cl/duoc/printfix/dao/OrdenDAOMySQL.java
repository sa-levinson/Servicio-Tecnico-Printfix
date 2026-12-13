package cl.duoc.printfix.dao;

import cl.duoc.printfix.conexion.ConexionBD;
import cl.duoc.printfix.model.Cliente;
import cl.duoc.printfix.model.Mantencion;
import cl.duoc.printfix.model.Orden;
import cl.duoc.printfix.model.Reparacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta de OrdenDAO para MySQL / MariaDB.
 * <p>
 * id_tipo 1 = Mantención, id_tipo 2 = Reparación (ver scripts/printfix_mysql.sql).
 * El cliente se guarda en su propia tabla; se identifica por su teléfono.
 * Si algo falla, el mensaje incluye el detalle que entrega la base de datos.
 */
public class OrdenDAOMySQL implements OrdenDAO {

    private static final int TIPO_MANTENCION = 1;
    private static final int TIPO_REPARACION = 2;

    @Override
    public List<Orden> obtenerTodos() throws PersistenciaException {
        List<Orden> lista = new ArrayList<>();
        String sql = "SELECT o.id, o.id_tipo, o.descripcion_falla, o.dias_entrega, o.tipo_impresora, "
                + "o.limpieza_cabezal, o.repuesto_original, c.id AS id_cliente, c.nombre, c.telefono "
                + "FROM orden o JOIN cliente c ON c.id = o.id_cliente ORDER BY o.id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"), rs.getString("telefono"));
                Orden o;
                if (rs.getInt("id_tipo") == TIPO_MANTENCION) {
                    o = new Mantencion(cliente,
                            rs.getString("descripcion_falla"),
                            rs.getInt("dias_entrega"),
                            rs.getString("tipo_impresora"),
                            rs.getBoolean("limpieza_cabezal"));
                } else {
                    o = new Reparacion(cliente,
                            rs.getString("descripcion_falla"),
                            rs.getInt("dias_entrega"),
                            rs.getBoolean("repuesto_original"));
                }
                o.setId(rs.getInt("id"));
                lista.add(o);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las órdenes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Orden orden) throws PersistenciaException {
        if (!(orden instanceof Mantencion) && !(orden instanceof Reparacion)) {
            throw new PersistenciaException("No fue posible insertar la orden: tipo no soportado.");
        }
        String sql = "INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, "
                + "tipo_impresora, limpieza_cabezal, repuesto_original) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                int idCliente = guardarCliente(con, orden.getCliente());
                asignarDatosOrden(ps, orden, idCliente);
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    throw new PersistenciaException("No fue posible insertar la orden.");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        orden.setId(claves.getInt(1));
                    }
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible insertar la orden: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Orden orden) throws PersistenciaException {
        if (!(orden instanceof Mantencion) && !(orden instanceof Reparacion)) {
            throw new PersistenciaException("No fue posible actualizar la orden: tipo no soportado.");
        }
        String sql = "UPDATE orden SET id_tipo = ?, id_cliente = ?, descripcion_falla = ?, dias_entrega = ?, "
                + "tipo_impresora = ?, limpieza_cabezal = ?, repuesto_original = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                int idCliente = guardarCliente(con, orden.getCliente());
                asignarDatosOrden(ps, orden, idCliente);
                ps.setInt(8, orden.getId());
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    throw new PersistenciaException("No fue posible actualizar la orden: no existe la orden "
                            + orden.getId() + ".");
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible actualizar la orden: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM orden WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible eliminar la orden: no existe la orden " + id + ".");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible eliminar la orden: " + ex.getMessage(), ex);
        }
    }

    // ---------------------------------------------------------------- apoyo

    /**
     * Asigna los parámetros 1 a 7 de INSERT/UPDATE. Las columnas que no corresponden
     * al tipo de la orden quedan en NULL.
     */
    private void asignarDatosOrden(PreparedStatement ps, Orden orden, int idCliente) throws SQLException {
        ps.setInt(2, idCliente);
        ps.setString(3, orden.getDescripcionFalla());
        ps.setInt(4, orden.getDiasEntrega());
        if (orden instanceof Mantencion m) {
            ps.setInt(1, TIPO_MANTENCION);
            ps.setString(5, m.getTipoImpresora());
            ps.setBoolean(6, m.isLimpiezaCabezal());
            ps.setNull(7, java.sql.Types.BOOLEAN);
        } else if (orden instanceof Reparacion r) {
            ps.setInt(1, TIPO_REPARACION);
            ps.setNull(5, java.sql.Types.VARCHAR);
            ps.setNull(6, java.sql.Types.BOOLEAN);
            ps.setBoolean(7, r.isRepuestoOriginal());
        }
    }

    /**
     * Busca al cliente por su teléfono: si existe actualiza su nombre, si no existe lo crea.
     *
     * @return id del cliente en la base de datos (también queda asignado en el objeto).
     */
    private int guardarCliente(Connection con, Cliente cliente) throws SQLException {
        try (PreparedStatement buscar = con.prepareStatement("SELECT id FROM cliente WHERE telefono = ?")) {
            buscar.setString(1, cliente.getTelefono());
            try (ResultSet rs = buscar.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    try (PreparedStatement upd = con.prepareStatement("UPDATE cliente SET nombre = ? WHERE id = ?")) {
                        upd.setString(1, cliente.getNombre());
                        upd.setInt(2, id);
                        upd.executeUpdate();
                    }
                    cliente.setId(id);
                    return id;
                }
            }
        }
        try (PreparedStatement ins = con.prepareStatement(
                "INSERT INTO cliente (nombre, telefono) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, cliente.getNombre());
            ins.setString(2, cliente.getTelefono());
            if (ins.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el cliente.");
            }
            try (ResultSet claves = ins.getGeneratedKeys()) {
                claves.next();
                int id = claves.getInt(1);
                cliente.setId(id);
                return id;
            }
        }
    }
}
