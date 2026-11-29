package Datos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import Logica.IMetodoPago;
import Logica.PagoEfectivo;
import Logica.PagoQR;
import Logica.PagoTarjeta;
import Logica.Venta;

public class daoVenta {
    private static final String CONSULTA = """
            SELECT v.*, j.ci AS ci_cajero, j.nombre AS nombre_cajero, j.codigo_empleado, j.turno
            FROM venta v JOIN cajero j ON j.id_cajero=v.id_cajero
            """;

    public int insertar(Connection c, int idApertura, Venta venta) throws SQLException {
        IMetodoPago metodo = venta.getMetodoPago();
        PagoEfectivo efectivo = metodo instanceof PagoEfectivo pago ? pago : null;
        PagoTarjeta tarjeta = metodo instanceof PagoTarjeta pago ? pago : null;
        PagoQR qr = metodo instanceof PagoQR pago ? pago : null;
        return dConsultas.insertar(c, """
                INSERT INTO venta
                (id_apertura,id_cliente,id_cajero,fecha_hora,subtotal,total_descuento,total_final,
                 metodo_pago,monto_recibido,cambio,ultimos4_digitos,tipo_tarjeta,numero_autorizacion,
                 codigo_transaccion,banco_origen)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """, idApertura, venta.getCliente() == null ? null : venta.getCliente().getIdPersona(),
                venta.getCajero().getIdPersona(), venta.getFechaHora(), venta.getSubtotal(),
                venta.getTotalDescuento(), venta.getTotalFinal(), metodo.obtenerTipo(),
                efectivo == null ? null : efectivo.getMontoRecibido(), efectivo == null ? null : efectivo.getCambio(),
                tarjeta == null ? null : tarjeta.getUltimos4Digitos(), tarjeta == null ? null : tarjeta.getTipoTarjeta(),
                tarjeta == null ? null : tarjeta.getNumeroAutorizacion(), qr == null ? null : qr.getCodigoTransaccion(),
                qr == null ? null : qr.getBancoOrigen());
    }

    public List<Venta> listarPorApertura(Connection c, int idApertura) throws SQLException {
        return dConsultas.listar(c, CONSULTA + " WHERE v.id_apertura=? ORDER BY v.fecha_hora,v.id_venta",
                this::leer, idApertura);
    }

    List<Venta> listarPorCajero(Connection c, int idCajero, LocalDateTime desde, LocalDateTime hasta)
            throws SQLException {
        return dConsultas.listar(c, CONSULTA + """
                WHERE v.id_cajero=? AND v.fecha_hora>=? AND v.fecha_hora<?
                ORDER BY v.fecha_hora,v.id_venta
                """, this::leer, idCajero, desde, hasta);
    }

    private Venta leer(ResultSet rs) throws SQLException {
        IMetodoPago medio = switch (rs.getString("metodo_pago")) {
            case "EFECTIVO" -> new PagoEfectivo(rs.getDouble("monto_recibido"), rs.getDouble("total_final"));
            case "TARJETA" -> new PagoTarjeta(rs.getString("ultimos4_digitos"), rs.getString("tipo_tarjeta"),
                    rs.getString("numero_autorizacion"));
            case "QR" -> new PagoQR(rs.getString("codigo_transaccion"), rs.getString("banco_origen"));
            default -> throw new SQLException("Método de pago desconocido en la base.");
        };
        medio.procesarPago();
        return new Venta(rs.getInt("id_venta"), rs.getObject("fecha_hora", LocalDateTime.class), null,
                daoCajero.leer(rs), rs.getDouble("subtotal"), rs.getDouble("total_descuento"),
                rs.getDouble("total_final"), medio);
    }
}
