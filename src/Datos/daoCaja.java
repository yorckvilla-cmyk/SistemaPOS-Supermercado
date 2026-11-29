package Datos;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import Logica.Caja;
import Logica.Cajero;

public class daoCaja {
    public Caja obtener(Connection c, boolean bloquear) throws SQLException {
        String sql = "SELECT id_caja,numero_caja,monto_inicial,estado_abierta FROM caja WHERE numero_caja=1";
        List<Caja> cajas = dConsultas.listar(c, sql + (bloquear ? " FOR UPDATE" : ""),
                rs -> new Caja(rs.getInt("id_caja"), rs.getInt("numero_caja"),
                        rs.getDouble("monto_inicial"), rs.getBoolean("estado_abierta")));
        if (cajas.isEmpty()) {
            throw new IllegalStateException("La caja Nº 1 no está registrada. Importe el script SQL.");
        }
        Caja caja = cajas.getFirst();
        cargarApertura(c, caja);
        return caja;
    }

    private void cargarApertura(Connection c, Caja caja) throws SQLException {
        dConsultas.listar(c, """
                SELECT a.id_apertura, a.fecha_apertura, j.id_cajero, j.ci AS ci_cajero,
                       j.nombre AS nombre_cajero, j.codigo_empleado, j.turno
                FROM apertura_caja a JOIN cajero j ON j.id_cajero=a.id_cajero
                WHERE a.id_caja=? ORDER BY a.id_apertura DESC LIMIT 1
                """, rs -> {
                    caja.cargarApertura(rs.getInt("id_apertura"),
                            rs.getObject("fecha_apertura", LocalDateTime.class), daoCajero.leer(rs));
                    return caja;
                }, caja.getIdCaja());
    }

    public int abrir(Connection c, Caja caja, Cajero cajero) throws SQLException {
        int id = dConsultas.insertar(c, """
                INSERT INTO apertura_caja (id_caja,id_cajero,fecha_apertura,monto_inicial) VALUES (?,?,?,?)
                """, caja.getIdCaja(), cajero.getIdPersona(), caja.getFechaApertura(), caja.getMontoInicial());
        dConsultas.actualizar(c, "UPDATE caja SET monto_inicial=?,estado_abierta=1 WHERE id_caja=?",
                caja.getMontoInicial(), caja.getIdCaja());
        return id;
    }

    public void cerrar(Connection c, Caja caja) throws SQLException {
        dConsultas.actualizar(c, "UPDATE caja SET estado_abierta=0 WHERE id_caja=?", caja.getIdCaja());
    }
}
