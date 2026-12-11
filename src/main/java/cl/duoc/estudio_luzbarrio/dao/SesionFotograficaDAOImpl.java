package cl.duoc.estudio_luzbarrio.dao;

import cl.duoc.estudio_luzbarrio.database.DatabaseConnection;
import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.Cliente;
import cl.duoc.estudio_luzbarrio.model.Productos;
import cl.duoc.estudio_luzbarrio.model.Retrato;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SesionFotograficaDAOImpl implements SesionFotograficaDAO {

    private static final int TIPO_RETRATO = 1;
    private static final int TIPO_PRODUCTOS = 2;

    @Override
    public List<SesionFotografica> obtenerTodas() throws PersistenciaException {
        List<SesionFotografica> sesiones = new ArrayList<>();
        List<Cliente> clientes = obtenerClientes();
        String sql = "SELECT * FROM sesion ORDER BY codigo";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sesiones.add(crearSesion(rs, clientes));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las sesiones.", e);
        }
        return sesiones;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM sesion WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código " + codigo + ".", e);
        }
    }

    @Override
    public void insertar(SesionFotografica sesion) throws PersistenciaException {
        String sql = "INSERT INTO sesion (descripcion, fecha_registro, id_cliente, id_tipo, id_estado, "
                + "personas, fotos_editadas, productos, fondos, codigo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, sesion);
            verificarFilaAfectada(ps.executeUpdate(), "No se pudo registrar la sesión " + sesion.getCodigo() + ".");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la sesión " + sesion.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(SesionFotografica sesion) throws PersistenciaException {
        String sql = "UPDATE sesion SET descripcion = ?, fecha_registro = ?, id_cliente = ?, id_tipo = ?, "
                + "id_estado = ?, personas = ?, fotos_editadas = ?, productos = ?, fondos = ? WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, sesion);
            verificarFilaAfectada(ps.executeUpdate(), "No se encontró la sesión " + sesion.getCodigo() + " para actualizar.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la sesión " + sesion.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM sesion WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarFilaAfectada(ps.executeUpdate(), "No se encontró la sesión " + codigo + " para eliminar.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la sesión " + codigo + ".", e);
        }
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre FROM cliente ORDER BY nombre";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes.", e);
        }
        return clientes;
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (codigo, nombre) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            verificarFilaAfectada(ps.executeUpdate(), "No se pudo registrar el cliente " + cliente.getCodigo() + ".");
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getCodigo() + ".", e);
        }
    }

    private SesionFotografica crearSesion(ResultSet rs, List<Cliente> clientes) throws SQLException, PersistenciaException {
        String codigo = rs.getString("codigo");
        try {
            Cliente cliente = buscarClientePorId(clientes, rs.getInt("id_cliente"));
            String estado = SesionFotografica.ESTADOS.get(rs.getInt("id_estado") - 1);
            int tipo = rs.getInt("id_tipo");
            if (tipo == TIPO_RETRATO) {
                return new Retrato(codigo, rs.getString("descripcion"), rs.getDate("fecha_registro").toLocalDate(),
                        estado, cliente, rs.getInt("personas"), rs.getInt("fotos_editadas"));
            }
            if (tipo == TIPO_PRODUCTOS) {
                return new Productos(codigo, rs.getString("descripcion"), rs.getDate("fecha_registro").toLocalDate(),
                        estado, cliente, rs.getInt("productos"), rs.getInt("fondos"));
            }
            throw new PersistenciaException("La sesión " + codigo + " tiene un tipo desconocido: " + tipo + ".");
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new PersistenciaException("La sesión " + codigo + " tiene datos inválidos en la base de datos.", e);
        }
    }

    private Cliente buscarClientePorId(List<Cliente> clientes, int idCliente) throws PersistenciaException {
        for (Cliente cliente : clientes) {
            if (cliente.getId() == idCliente) {
                return cliente;
            }
        }
        throw new PersistenciaException("No existe el cliente con id " + idCliente + ".");
    }

    private void asignarDatos(PreparedStatement ps, SesionFotografica sesion) throws SQLException {
        ps.setString(1, sesion.getDescripcion());
        ps.setDate(2, Date.valueOf(sesion.getFechaRegistro()));
        ps.setInt(3, sesion.getCliente().getId());
        ps.setInt(5, SesionFotografica.ESTADOS.indexOf(sesion.getEstado()) + 1);
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.INTEGER);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.INTEGER);
        if (sesion instanceof Retrato retrato) {
            ps.setInt(4, TIPO_RETRATO);
            ps.setInt(6, retrato.getPersonasParticipantes());
            ps.setInt(7, retrato.getFotografiasEditadas());
        } else if (sesion instanceof Productos productos) {
            ps.setInt(4, TIPO_PRODUCTOS);
            ps.setInt(8, productos.getProductosFotografiados());
            ps.setInt(9, productos.getFondosUtilizados());
        }
        ps.setString(10, sesion.getCodigo());
    }

    private void verificarFilaAfectada(int filasAfectadas, String mensajeError) throws PersistenciaException {
        if (filasAfectadas != 1) {
            throw new PersistenciaException(mensajeError);
        }
    }
}
