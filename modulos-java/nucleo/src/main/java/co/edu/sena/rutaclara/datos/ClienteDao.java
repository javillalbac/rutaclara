package co.edu.sena.rutaclara.datos;

import co.edu.sena.rutaclara.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla cliente con JDBC: insercion, consulta, actualizacion y eliminacion.
 * Todas las sentencias usan parametros para evitar inyeccion SQL.
 */
public class ClienteDao {

    private static final String COLUMNAS = "id_cliente, nombre, telefono, correo, autoriza_datos";

    /** Inserta el cliente y devuelve el id generado. */
    public int insertar(Cliente cliente) throws DatosException {
        String sql = "INSERT INTO cliente (nombre, telefono, correo, autoriza_datos) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBd.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(sentencia, cliente);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                llaves.next();
                return llaves.getInt(1);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("Ya existe un cliente con ese telefono.", e);
        } catch (SQLException e) {
            throw new DatosException("No fue posible guardar el cliente.", e);
        }
    }

    /** Lista los clientes cuyo nombre o telefono contiene el texto (vacio = todos). */
    public List<Cliente> buscar(String texto) throws DatosException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE nombre LIKE ? OR telefono LIKE ? ORDER BY nombre";
        String patron = "%" + (texto == null ? "" : texto.trim().replace("\\", "\\\\")
                .replace("%", "\\%").replace("_", "\\_")) + "%";
        try (Connection conexion = ConexionBd.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            try (ResultSet filas = sentencia.executeQuery()) {
                List<Cliente> clientes = new ArrayList<>();
                while (filas.next()) {
                    clientes.add(convertir(filas));
                }
                return clientes;
            }
        } catch (SQLException e) {
            throw new DatosException("No fue posible consultar los clientes.", e);
        }
    }

    public Optional<Cliente> consultar(int id) throws DatosException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE id_cliente = ?";
        try (Connection conexion = ConexionBd.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.of(convertir(filas)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatosException("No fue posible consultar el cliente.", e);
        }
    }

    /** Devuelve falso si el cliente no existe. */
    public boolean actualizar(Cliente cliente) throws DatosException {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ?, correo = ?, autoriza_datos = ? WHERE id_cliente = ?";
        try (Connection conexion = ConexionBd.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignar(sentencia, cliente);
            sentencia.setInt(5, cliente.id());
            return sentencia.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("Ya existe un cliente con ese telefono.", e);
        } catch (SQLException e) {
            throw new DatosException("No fue posible actualizar el cliente.", e);
        }
    }

    /** Devuelve falso si el cliente no existe. */
    public boolean eliminar(int id) throws DatosException {
        try (Connection conexion = ConexionBd.abrir();
                PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM cliente WHERE id_cliente = ?")) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("No se puede eliminar: el cliente tiene pedidos.", e);
        } catch (SQLException e) {
            throw new DatosException("No fue posible eliminar el cliente.", e);
        }
    }

    private void asignar(PreparedStatement sentencia, Cliente cliente) throws SQLException {
        sentencia.setString(1, cliente.nombre());
        sentencia.setString(2, cliente.telefono());
        sentencia.setString(3, cliente.correo());
        sentencia.setBoolean(4, cliente.autorizaDatos());
    }

    private Cliente convertir(ResultSet fila) throws SQLException {
        return new Cliente(fila.getInt("id_cliente"), fila.getString("nombre"), fila.getString("telefono"),
                fila.getString("correo"), fila.getBoolean("autoriza_datos"));
    }
}
