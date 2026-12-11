package cl.duoc.limpiasur.dao;

import cl.duoc.limpiasur.conexion.ConexionBD;
import cl.duoc.limpiasur.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClienteDAOImpl implements ClienteDAO {

    private static final int ERROR_DUPLICADO = 1062;
    private static final int ERROR_CLAVE_FORANEA = 1451;

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, rut, nombre_completo, telefono
                FROM cliente
                ORDER BY nombre_completo
                """;

        List<Cliente> lista = new ArrayList<>();
        Map<Integer, Cliente> clientesPorId = new HashMap<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCliente = rs.getInt("cliente_id");
                Cliente cliente = clientesPorId.get(idCliente);
                if (cliente == null) {
                    cliente = new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                    cliente.setId(idCliente);
                    clientesPorId.put(idCliente, cliente);
                }
                lista.add(cliente);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = """
                INSERT INTO cliente (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo registrar el cliente en la base de datos.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del cliente.");
                }
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = """
                UPDATE cliente
                SET rut = ?, nombre_completo = ?, telefono = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el cliente con ID " + cliente.getId() + " para actualizar.");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe otro cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No fue posible actualizar los datos del cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el cliente con ID " + id + " para eliminar.");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_CLAVE_FORANEA) {
                throw new PersistenciaException("No se puede eliminar el cliente porque tiene prendas registradas.", e);
            }
            throw new PersistenciaException("No fue posible eliminar el cliente.", e);
        }
    }
}