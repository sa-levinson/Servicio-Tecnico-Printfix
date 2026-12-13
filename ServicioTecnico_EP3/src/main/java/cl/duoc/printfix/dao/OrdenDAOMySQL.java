package cl.duoc.printfix.dao;

import cl.duoc.printfix.conexion.ConexionBD;
import cl.duoc.printfix.model.Mantencion;
import cl.duoc.printfix.model.Orden;
import cl.duoc.printfix.model.Reparacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de OrdenDAO para MySQL.
 * id_tipo 1 = Mantención, id_tipo 2 = Reparación (ver scripts/printfix_mysql.sql).
 * Si algo falla, el mensaje incluye el detalle que entrega MySQL.
 */
public class OrdenDAOMySQL implements OrdenDAO {

    private static final int TIPO_MANTENCION = 1;
    private static final int TIPO_REPARACION = 2;

    @Override
    public List<Orden> obtenerTodos() throws PersistenciaException {
        List<Orden> lista = new ArrayList<>();
        String sql = "SELECT id, id_tipo, nombre_cliente, descripcion_falla, dias_entrega, "
                + "tipo_impresora, limpieza_cabezal, repuesto_original FROM orden ORDER BY id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Orden o;
                if (rs.getInt("id_tipo") == TIPO_MANTENCION) {
                    o = new Mantencion(
                            rs.getString("nombre_cliente"),
                            rs.getString("descripcion_falla"),
                            rs.getInt("dias_entrega"),
                            rs.getString("tipo_impresora"),
                            rs.getBoolean("limpieza_cabezal"));
                } else {
                    o = new Reparacion(
                            rs.getString("nombre_cliente"),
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
        if (orden instanceof Mantencion m) {
            String sql = "INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, "
                    + "tipo_impresora, limpieza_cabezal) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, TIPO_MANTENCION);
                ps.setString(2, m.getNombreCliente());
                ps.setString(3, m.getDescripcionFalla());
                ps.setInt(4, m.getDiasEntrega());
                ps.setString(5, m.getTipoImpresora());
                ps.setBoolean(6, m.isLimpiezaCabezal());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No fue posible insertar la orden.");
                }
            } catch (SQLException ex) {
                throw new PersistenciaException("No fue posible insertar la orden: " + ex.getMessage(), ex);
            }
        } else if (orden instanceof Reparacion r) {
            String sql = "INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, "
                    + "repuesto_original) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, TIPO_REPARACION);
                ps.setString(2, r.getNombreCliente());
                ps.setString(3, r.getDescripcionFalla());
                ps.setInt(4, r.getDiasEntrega());
                ps.setBoolean(5, r.isRepuestoOriginal());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No fue posible insertar la orden.");
                }
            } catch (SQLException ex) {
                throw new PersistenciaException("No fue posible insertar la orden: " + ex.getMessage(), ex);
            }
        } else {
            throw new PersistenciaException("No fue posible insertar la orden: tipo no soportado.");
        }
    }

    @Override
    public void actualizar(Orden orden) throws PersistenciaException {
        if (orden instanceof Mantencion m) {
            String sql = "UPDATE orden SET nombre_cliente = ?, descripcion_falla = ?, dias_entrega = ?, "
                    + "tipo_impresora = ?, limpieza_cabezal = ? WHERE id = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getNombreCliente());
                ps.setString(2, m.getDescripcionFalla());
                ps.setInt(3, m.getDiasEntrega());
                ps.setString(4, m.getTipoImpresora());
                ps.setBoolean(5, m.isLimpiezaCabezal());
                ps.setInt(6, m.getId());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No fue posible actualizar la orden.");
                }
            } catch (SQLException ex) {
                throw new PersistenciaException("No fue posible actualizar la orden: " + ex.getMessage(), ex);
            }
        } else if (orden instanceof Reparacion r) {
            String sql = "UPDATE orden SET nombre_cliente = ?, descripcion_falla = ?, dias_entrega = ?, "
                    + "repuesto_original = ? WHERE id = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, r.getNombreCliente());
                ps.setString(2, r.getDescripcionFalla());
                ps.setInt(3, r.getDiasEntrega());
                ps.setBoolean(4, r.isRepuestoOriginal());
                ps.setInt(5, r.getId());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No fue posible actualizar la orden.");
                }
            } catch (SQLException ex) {
                throw new PersistenciaException("No fue posible actualizar la orden: " + ex.getMessage(), ex);
            }
        } else {
            throw new PersistenciaException("No fue posible actualizar la orden: tipo no soportado.");
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM orden WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible eliminar la orden.");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible eliminar la orden: " + ex.getMessage(), ex);
        }
    }
}
