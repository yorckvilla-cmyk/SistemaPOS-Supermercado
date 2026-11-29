package Datos;

import java.sql.Connection;
import java.sql.SQLException;

import Logica.DetalleVenta;

public class daoDetalleVenta {
    public int insertar(Connection c, int idVenta, DetalleVenta detalle) throws SQLException {
        return dConsultas.insertar(c, """
                INSERT INTO detalle_venta
                (id_venta,id_producto,codigo_producto,nombre_producto,cantidad,precio_unitario,subtotal_linea)
                VALUES (?,?,?,?,?,?,?)
                """, idVenta, detalle.getProducto().getIdProducto(), detalle.getProducto().getCodigo(),
                detalle.getProducto().getNombre(), detalle.getCantidad(), detalle.getPrecioUnitario(),
                detalle.getSubtotalLinea());
    }
}
