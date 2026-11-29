package Datos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import Logica.Cliente;

public class daoCliente {
    private final dConexion conexion = new dConexion();

    private Cliente leer(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id_cliente"), rs.getString("ci"), rs.getString("nombre"),
                rs.getString("nit"), rs.getString("razon_social"));
    }

    public List<Cliente> listar(String buscar) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.listar(c, """
                    SELECT * FROM cliente WHERE activo=1
                    AND LOCATE(?, CONCAT_WS(' ', ci, nombre, nit, razon_social))>0 ORDER BY nombre, id_cliente
                    """, this::leer, buscar.strip());
        }
    }

    public Cliente buscarActivo(Connection c, int id) throws SQLException {
        return dConsultas.listar(c, "SELECT * FROM cliente WHERE id_cliente=? AND activo=1 FOR UPDATE",
                this::leer, id).stream().findFirst().orElse(null);
    }

    public int insertar(Cliente cliente) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.insertar(c, "INSERT INTO cliente (ci,nombre,nit,razon_social) VALUES (?,?,?,?)",
                    cliente.getCi(), cliente.getNombre(), cliente.getNit(), cliente.getRazonSocial());
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        try (Connection c = conexion.conectar()) {
            dConsultas.actualizar(c, "UPDATE cliente SET ci=?,nombre=?,nit=?,razon_social=? WHERE id_cliente=? AND activo=1",
                    cliente.getCi(), cliente.getNombre(), cliente.getNit(), cliente.getRazonSocial(), cliente.getIdPersona());
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = conexion.conectar()) {
            dConsultas.actualizar(c, "UPDATE cliente SET activo=0 WHERE id_cliente=?", id);
        }
    }
}
