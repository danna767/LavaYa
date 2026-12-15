package cl.examen.lavaya.dao;

import cl.examen.lavaya.conexion.ConexionBD;
import cl.examen.lavaya.model.Cliente;
import cl.examen.lavaya.model.Encargo;
import cl.examen.lavaya.model.EncargoCalzado;
import cl.examen.lavaya.model.EncargoRopa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EncargoMysqlDAO implements EncargoDAO {

    private static final int ROPA = 1;
    private static final int CALZADO = 2;

    @Override
    public List<Encargo> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT e.codigo, e.id_tipo, e.descripcion, e.estado, e.peso, e.planchado,
                       e.material, e.pares, c.rut, c.nombre, c.telefono
                FROM encargo e
                JOIN cliente c ON c.rut = e.rut_cliente
                ORDER BY e.codigo
                """;

        List<Encargo> encargos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                encargos.add(leerEncargo(filas));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar los encargos", e);
        }
        return encargos;
    }

    @Override
    public void insertar(Encargo encargo) throws PersistenciaException {
        String sql = """
                INSERT INTO encargo (id_tipo, descripcion, estado, rut_cliente, peso, planchado,
                                     material, pares, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarDatos(sentencia, encargo);
            sentencia.setString(9, encargo.getCodigo());

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el encargo: no se insertó exactamente una fila.");
            }

        } catch (SQLException e) {
            throw error("registrar el encargo", e);
        }
    }

    @Override
    public void actualizar(Encargo encargo) throws PersistenciaException {
        String sql = """
                UPDATE encargo
                SET id_tipo = ?, descripcion = ?, estado = ?, rut_cliente = ?, peso = ?,
                    planchado = ?, material = ?, pares = ?
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarDatos(sentencia, encargo);
            sentencia.setString(9, encargo.getCodigo());

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo actualizar: el encargo ya no existe.");
            }

        } catch (SQLException e) {
            throw error("actualizar el encargo", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM encargo WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo eliminar: el encargo ya no existe.");
            }

        } catch (SQLException e) {
            throw error("eliminar el encargo", e);
        }
    }

    private PersistenciaException error(String operacion, Exception causa) {
        String ayuda = "Revisa los datos ingresados y la configuración de MySQL.";

        if (causa instanceof SQLException sql) {
            String estado = sql.getSQLState();
            int codigo = sql.getErrorCode();

            if (codigo == 1049 || codigo == 1146) {
                ayuda = "Ejecuta el script scripts/lavaya_mysql.sql para crear la base y las tablas.";
            } else if (codigo == 1062) {
                ayuda = "Ya existe un encargo con ese código.";
            } else if (codigo == 1452) {
                ayuda = "El cliente asociado no está registrado.";
            } else if (estado != null && estado.startsWith("28")) {
                ayuda = "Acceso denegado: revisa el usuario y la clave en ConexionBD.";
            } else if (estado != null && estado.startsWith("08")) {
                ayuda = "No hay conexión con MySQL. Verifica que esté iniciado en Laragon.";
            }
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + ayuda, causa);
    }

    private Encargo leerEncargo(ResultSet fila) throws SQLException {
        String codigo = fila.getString("codigo");
        String descripcion = fila.getString("descripcion");
        Cliente cliente = new Cliente(
                fila.getString("rut"),
                fila.getString("nombre"),
                fila.getString("telefono"));

        Encargo encargo = switch (fila.getInt("id_tipo")) {
            case ROPA -> new EncargoRopa(codigo, descripcion, cliente,
                    fila.getBoolean("planchado"),
                    fila.getInt("peso"));
            case CALZADO -> new EncargoCalzado(codigo, descripcion, cliente,
                    fila.getString("material"),
                    fila.getInt("pares"));
            default -> throw new SQLException("Tipo de encargo fuera del catálogo esperado.");
        };

        encargo.setEstado(fila.getString("estado"));
        return encargo;
    }

    private void asignarDatos(PreparedStatement sentencia, Encargo encargo) throws SQLException {
        sentencia.setString(2, encargo.getDescripcion());
        sentencia.setString(3, encargo.getEstado());
        sentencia.setString(4, encargo.getCliente().getRut());

        if (encargo instanceof EncargoRopa ropa) {
            sentencia.setInt(1, ROPA);
            sentencia.setInt(5, ropa.getPeso());
            sentencia.setBoolean(6, ropa.isPlanchado());
            sentencia.setNull(7, Types.VARCHAR);
            sentencia.setNull(8, Types.INTEGER);
        } else if (encargo instanceof EncargoCalzado calzado) {
            sentencia.setInt(1, CALZADO);
            sentencia.setNull(5, Types.INTEGER);
            sentencia.setNull(6, Types.BOOLEAN);
            sentencia.setString(7, calzado.getMaterial());
            sentencia.setInt(8, calzado.getPares());
        } else {
            throw new SQLException("Tipo de encargo fuera del catálogo esperado.");
        }
    }
}
