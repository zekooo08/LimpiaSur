package cl.duoc.limpiasur.dao;

import cl.duoc.limpiasur.conexion.ConexionBD;
import cl.duoc.limpiasur.model.Cliente;
import cl.duoc.limpiasur.model.EstadoPrenda;
import cl.duoc.limpiasur.model.Prenda;
import cl.duoc.limpiasur.model.PrendaCotidiana;
import cl.duoc.limpiasur.model.PrendaDelicada;
import cl.duoc.limpiasur.model.RopaCamaHogar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PrendaDAOImpl implements PrendaDAO {

    private static final int TIPO_COTIDIANA = 1;
    private static final int TIPO_CAMA_HOGAR = 2;
    private static final int TIPO_DELICADA = 3;

    private static final int MAX_PRENDAS_POR_CLIENTE = 5;
    private static final int ERROR_DUPLICADO = 1062;

    @Override
    public List<Prenda> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT p.id, p.codigo_ticket, p.id_tipo, p.descripcion, p.color_principal,
                       p.peso, p.urgencia_dias, p.estado,
                       p.tipo_tela, p.cantidad_manchas,
                       p.tamano, p.desmanchado_profundo,
                       p.tipo_cuidado, p.nivel_fragilidad,
                       c.id AS cliente_id, c.rut, c.nombre_completo, c.telefono
                FROM prenda p
                INNER JOIN cliente c ON p.id_cliente = c.id
                ORDER BY p.id
                """;

        List<Prenda> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                cliente.setId(rs.getInt("cliente_id"));

                int id = rs.getInt("id");
                String codigoTicket = rs.getString("codigo_ticket");
                int idTipo = rs.getInt("id_tipo");
                String descripcion = rs.getString("descripcion");
                String colorPrincipal = rs.getString("color_principal");
                double peso = rs.getDouble("peso");
                int urgenciaDias = rs.getInt("urgencia_dias");
                EstadoPrenda estado = EstadoPrenda.desdeEtiqueta(rs.getString("estado"));

                Prenda prenda;
                if (idTipo == TIPO_COTIDIANA) {
                    prenda = new PrendaCotidiana(
                            codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias,
                            rs.getString("tipo_tela"),
                            rs.getInt("cantidad_manchas")
                    );
                } else if (idTipo == TIPO_CAMA_HOGAR) {
                    prenda = new RopaCamaHogar(
                            codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias,
                            rs.getString("tamano"),
                            rs.getBoolean("desmanchado_profundo")
                    );
                } else if (idTipo == TIPO_DELICADA) {
                    prenda = new PrendaDelicada(
                            codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias,
                            rs.getString("tipo_cuidado"),
                            rs.getString("nivel_fragilidad")
                    );
                } else {
                    throw new PersistenciaException("Tipo de prenda no reconocido en la base de datos: " + idTipo);
                }

                prenda.setId(id);
                prenda.setEstado(estado);
                lista.add(prenda);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener el listado de prendas desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Prenda prenda) throws PersistenciaException {
        String sql = """
                INSERT INTO prenda (codigo_ticket, id_cliente, id_tipo, descripcion, color_principal,
                                    peso, urgencia_dias, estado,
                                    tipo_tela, cantidad_manchas,
                                    tamano, desmanchado_profundo,
                                    tipo_cuidado, nivel_fragilidad)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            validarLimitesNegocio(conn, prenda, 0);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                cargarParametros(ps, prenda);

                int filas = ps.executeUpdate();
                if (filas != 1) {
                    throw new PersistenciaException("No se pudo registrar la prenda en la base de datos.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        prenda.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("No se obtuvo el identificador generado de la prenda.");
                    }
                }
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe una orden con el ticket " + prenda.getCodigoTicket() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar la prenda en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Prenda prenda) throws PersistenciaException {
        String sql = """
                UPDATE prenda
                SET codigo_ticket = ?, id_cliente = ?, id_tipo = ?, descripcion = ?, color_principal = ?,
                    peso = ?, urgencia_dias = ?, estado = ?,
                    tipo_tela = ?, cantidad_manchas = ?,
                    tamano = ?, desmanchado_profundo = ?,
                    tipo_cuidado = ?, nivel_fragilidad = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            validarLimitesNegocio(conn, prenda, prenda.getId());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                cargarParametros(ps, prenda);
                ps.setInt(15, prenda.getId());

                int filas = ps.executeUpdate();
                if (filas != 1) {
                    throw new PersistenciaException("No se encontró la prenda con ID " + prenda.getId() + " para actualizar.");
                }
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe otra orden con el ticket " + prenda.getCodigoTicket() + ".", e);
            }
            throw new PersistenciaException("No fue posible actualizar los datos de la prenda.", e);
        }
    }

    @Override
    public void actualizarEstado(int id, EstadoPrenda nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE prenda SET estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.getEtiqueta());
            ps.setInt(2, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró la prenda con ID " + id + " para actualizar su estado.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el estado de la prenda.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM prenda WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró la prenda con ID " + id + " para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la prenda.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Prenda prenda) throws SQLException, PersistenciaException {
        int idTipo = obtenerIdTipo(prenda);

        ps.setString(1, prenda.getCodigoTicket());
        ps.setInt(2, prenda.getCliente().getId());
        ps.setInt(3, idTipo);
        ps.setString(4, prenda.getDescripcion());
        ps.setString(5, prenda.getColorPrincipal());
        ps.setDouble(6, prenda.getPeso());
        ps.setInt(7, prenda.getUrgenciaDias());
        ps.setString(8, prenda.getEstado().getEtiqueta());

        if (prenda instanceof PrendaCotidiana cotidiana) {
            ps.setString(9, cotidiana.getTipoTela());
            ps.setInt(10, cotidiana.getCantidadManchas());
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.BOOLEAN);
            ps.setNull(13, Types.VARCHAR);
            ps.setNull(14, Types.VARCHAR);
        } else if (prenda instanceof RopaCamaHogar camaHogar) {
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setString(11, camaHogar.getTamano());
            ps.setBoolean(12, camaHogar.isDesmanchadoProfundo());
            ps.setNull(13, Types.VARCHAR);
            ps.setNull(14, Types.VARCHAR);
        } else if (prenda instanceof PrendaDelicada delicada) {
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.BOOLEAN);
            ps.setString(13, delicada.getTipoCuidado());
            ps.setString(14, delicada.getNivelFragilidad());
        } else {
            throw new PersistenciaException("Tipo de prenda no soportado.");
        }
    }

    private void validarLimitesNegocio(Connection conn, Prenda prenda, int idExcluir)
            throws SQLException, PersistenciaException {

        // R2: máximo 5 prendas por cliente
        int prendasDelCliente = contarPrendasDeCliente(conn, prenda.getCliente().getId(), idExcluir);
        if (prenda.getEstado() != EstadoPrenda.ENTREGADA
                && prendasDelCliente >= MAX_PRENDAS_POR_CLIENTE) {
            throw new PersistenciaException(
                    "El cliente " + prenda.getCliente().getNombreCompleto()
                            + " ya alcanzó el límite máximo de " + MAX_PRENDAS_POR_CLIENTE + " prendas."
            );
        }

        // R3: capacidad máxima sin entregar por tipo
        if (prenda.getEstado() != EstadoPrenda.ENTREGADA) {
            int idTipo = obtenerIdTipo(prenda);
            int capacidadMaxima = obtenerCapacidadMaxima(prenda);
            int activasDelTipo = contarSinEntregarPorTipo(conn, idTipo, idExcluir);
            if (activasDelTipo >= capacidadMaxima) {
                throw new PersistenciaException(
                        "Capacidad máxima alcanzada: ya existen " + capacidadMaxima
                                + " registros sin entregar de " + prenda.getTipo() + "."
                );
            }
        }
    }

    private int contarPrendasDeCliente(Connection conn, int idCliente, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM prenda WHERE id_cliente = ? AND estado <> ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.setString(2, EstadoPrenda.ENTREGADA.getEtiqueta());
            ps.setInt(3, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int contarSinEntregarPorTipo(Connection conn, int idTipo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM prenda WHERE id_tipo = ? AND estado <> ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTipo);
            ps.setString(2, EstadoPrenda.ENTREGADA.getEtiqueta());
            ps.setInt(3, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int obtenerIdTipo(Prenda prenda) throws PersistenciaException {
        if (prenda instanceof PrendaCotidiana) {
            return TIPO_COTIDIANA;
        }
        if (prenda instanceof RopaCamaHogar) {
            return TIPO_CAMA_HOGAR;
        }
        if (prenda instanceof PrendaDelicada) {
            return TIPO_DELICADA;
        }
        throw new PersistenciaException("Tipo de prenda no soportado.");
    }

    private int obtenerCapacidadMaxima(Prenda prenda) throws PersistenciaException {
        if (prenda instanceof PrendaCotidiana) {
            return PrendaCotidiana.CAPACIDAD_MAXIMA;
        }
        if (prenda instanceof RopaCamaHogar) {
            return RopaCamaHogar.CAPACIDAD_MAXIMA;
        }
        if (prenda instanceof PrendaDelicada) {
            return PrendaDelicada.CAPACIDAD_MAXIMA;
        }
        throw new PersistenciaException("Tipo de prenda no soportado.");
    }
}