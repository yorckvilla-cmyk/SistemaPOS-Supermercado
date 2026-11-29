package Datos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import Logica.Producto;

public class daoProducto {
    private final dConexion conexion = new dConexion();

    private Producto leer(ResultSet rs) throws SQLException {
        return new Producto(rs.getInt("id_producto"), rs.getString("codigo"), rs.getString("nombre"),
                rs.getDouble("precio_unitario"), rs.getInt("stock"));
    }

    public List<Producto> listar(String buscar) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.listar(c, """
                    SELECT * FROM producto WHERE activo=1 AND LOCATE(?, CONCAT_WS(' ', codigo, nombre))>0
                    ORDER BY nombre, id_producto
                    """, this::leer, buscar.strip());
        }
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.listar(c, "SELECT * FROM producto WHERE codigo=? AND activo=1",
                    this::leer, codigo).stream().findFirst().orElse(null);
        }
    }

    public Producto buscarParaVenta(Connection c, int id) throws SQLException {
        return dConsultas.listar(c, "SELECT * FROM producto WHERE id_producto=? AND activo=1 FOR UPDATE",
                this::leer, id).stream().findFirst().orElse(null);
    }

    public int insertar(Producto p) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.insertar(c, """
                    INSERT INTO producto (codigo,nombre,precio_unitario,stock) VALUES (?,?,?,?)
                    """, p.getCodigo(), p.getNombre(), p.getPrecioUnitario(), p.getStock());
        }
    }

    public void actualizar(Producto p, int stockAnterior) throws SQLException {
        try (Connection c = conexion.conectar()) {
            int filas = dConsultas.actualizar(c, """
                    UPDATE producto SET codigo=?,nombre=?,precio_unitario=?,stock=?
                    WHERE id_producto=? AND activo=1 AND stock=?
                    """, p.getCodigo(), p.getNombre(), p.getPrecioUnitario(), p.getStock(),
                    p.getIdProducto(), stockAnterior);
            if (filas == 0) {
                throw new IllegalStateException("El stock o el estado cambió. Actualice la lista antes de editar.");
            }
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = conexion.conectar()) {
            dConsultas.actualizar(c, "UPDATE producto SET activo=0 WHERE id_producto=?", id);
        }
    }

    public void guardarStock(Connection c, Producto p) throws SQLException {
        dConsultas.actualizar(c, "UPDATE producto SET stock=? WHERE id_producto=?", p.getStock(), p.getIdProducto());
    }
}
