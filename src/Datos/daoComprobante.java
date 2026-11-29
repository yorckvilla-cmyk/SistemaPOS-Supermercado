package Datos;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import Logica.Comprobante;
import Logica.Factura;
import Logica.IImprimible;
import Logica.Ticket;

public class daoComprobante {
    public record Resumen(String numero, String tipo, LocalDateTime fechaEmision, double montoTotal, String texto) {
        public IImprimible comoImprimible() {
            return () -> texto;
        }
    }

    public int insertar(Connection c, int idVenta, Comprobante comprobante) throws SQLException {
        Factura factura = comprobante instanceof Factura f ? f : null;
        Ticket ticket = comprobante instanceof Ticket t ? t : null;
        return dConsultas.insertar(c, """
                INSERT INTO comprobante
                (id_venta,tipo,numero,fecha_emision,monto_total,nit_cliente,codigo_control,codigo_autorizacion,
                 leyenda_pie,texto)
                VALUES (?,?,?,?,?,?,?,?,?,?)
                """, idVenta, factura == null ? "TICKET" : "FACTURA", comprobante.getNumero(),
                comprobante.getFechaEmision(), comprobante.getMontoTotal(),
                factura == null ? null : factura.getNitCliente(), factura == null ? null : factura.getCodigoControl(),
                factura == null ? null : factura.getCodigoAutorizacion(), ticket == null ? null : ticket.getLeyendaPie(),
                comprobante.generarFormatoTexto());
    }

    public IImprimible buscarPorNumero(String numero) throws SQLException {
        try (Connection c = new dConexion().conectar()) {
            String texto = dConsultas.listar(c, "SELECT texto FROM comprobante WHERE numero=?",
                    rs -> rs.getString("texto"), numero).stream().findFirst().orElse(null);
            return texto == null ? null : () -> texto;
        }
    }

    public List<Resumen> listar(String buscar) throws SQLException {
        String filtro = buscar == null ? "" : buscar.strip();
        try (Connection c = new dConexion().conectar()) {
            return dConsultas.listar(c, """
                    SELECT numero, tipo, fecha_emision, monto_total, texto
                    FROM comprobante
                    WHERE LOCATE(?, CONCAT_WS(' ', numero, tipo, IFNULL(nit_cliente, ''))) > 0
                    ORDER BY id_comprobante DESC
                    """, rs -> new Resumen(
                        rs.getString("numero"),
                        rs.getString("tipo"),
                        rs.getObject("fecha_emision", LocalDateTime.class),
                        rs.getDouble("monto_total"),
                        rs.getString("texto")), filtro);
        }
    }
}
