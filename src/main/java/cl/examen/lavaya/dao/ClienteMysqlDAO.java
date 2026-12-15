package cl.examen.lavaya.dao;

import cl.examen.lavaya.conexion.ConexionBD;
import cl.examen.lavaya.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMysqlDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";

        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                clientes.add(new Cliente(
                        filas.getString("rut"),
                        filas.getString("nombre"),
                        filas.getString("telefono")));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar los clientes", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getTelefono());

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el cliente: no se insertó exactamente una fila.");
            }

        } catch (SQLException e) {
            throw error("registrar el cliente", e);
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
                ayuda = "Ya existe un cliente con ese RUT.";
            } else if (estado != null && estado.startsWith("28")) {
                ayuda = "Acceso denegado: revisa el usuario y la clave en ConexionBD.";
            } else if (estado != null && estado.startsWith("08")) {
                ayuda = "No hay conexión con MySQL. Verifica que esté iniciado en Laragon.";
            }
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + ayuda, causa);
    }
}
