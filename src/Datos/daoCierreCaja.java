package Datos;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Logica.Caja;
import Logica.CierreCaja;

public class daoCierreCaja {
    private record FilaCierre(int id, LocalDateTime fecha, Caja caja) {}

    public int insertar(Connection c, Caja caja, CierreCaja cierre) throws SQLException {
        return dConsultas.insertar(c, """
                INSERT INTO cierre_caja (id_apertura,fecha_cierre,total_efectivo,total_tarjeta,total_qr,total_general)
                VALUES (?,?,?,?,?,?)
                """, caja.getIdApertura(), cierre.getFechaCierre(), cierre.getTotalEfectivo(),
                cierre.getTotalTarjeta(), cierre.getTotalQR(), cierre.getTotalGeneral());
    }

    public List<CierreCaja> listar(LocalDate fecha) throws SQLException {
        try (Connection c = new dConexion().conectar()) {
            List<FilaCierre> filas = dConsultas.listar(c, """
                    SELECT s.id_cierre,s.fecha_cierre,k.id_caja,k.numero_caja,a.id_apertura,
                           a.fecha_apertura,a.monto_inicial
                    FROM cierre_caja s JOIN apertura_caja a ON a.id_apertura=s.id_apertura
                    JOIN caja k ON k.id_caja=a.id_caja
                    WHERE s.fecha_cierre>=? AND s.fecha_cierre<? ORDER BY s.fecha_cierre, s.id_cierre
                    """, rs -> {
                        Caja caja = new Caja(rs.getInt("id_caja"), rs.getInt("numero_caja"),
                                rs.getDouble("monto_inicial"), false);
                        caja.cargarApertura(rs.getInt("id_apertura"),
                                rs.getObject("fecha_apertura", LocalDateTime.class), null);
                        return new FilaCierre(rs.getInt("id_cierre"), rs.getObject("fecha_cierre", LocalDateTime.class), caja);
                    }, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
            return hidratar(c, filas);
        }
    }

    public List<CierreCaja> listarTodos() throws SQLException {
        try (Connection c = new dConexion().conectar()) {
            List<FilaCierre> filas = dConsultas.listar(c, """
                    SELECT s.id_cierre,s.fecha_cierre,k.id_caja,k.numero_caja,a.id_apertura,
                           a.fecha_apertura,a.monto_inicial
                    FROM cierre_caja s JOIN apertura_caja a ON a.id_apertura=s.id_apertura
                    JOIN caja k ON k.id_caja=a.id_caja
                    ORDER BY s.fecha_cierre DESC, s.id_cierre DESC
                    """, rs -> {
                        Caja caja = new Caja(rs.getInt("id_caja"), rs.getInt("numero_caja"),
                                rs.getDouble("monto_inicial"), false);
                        caja.cargarApertura(rs.getInt("id_apertura"),
                                rs.getObject("fecha_apertura", LocalDateTime.class), null);
                        return new FilaCierre(rs.getInt("id_cierre"), rs.getObject("fecha_cierre", LocalDateTime.class), caja);
                    });
            return hidratar(c, filas);
        }
    }

    private List<CierreCaja> hidratar(Connection c, List<FilaCierre> filas) throws SQLException {
        List<CierreCaja> cierres = new ArrayList<>();
        daoVenta ventas = new daoVenta();
        for (FilaCierre fila : filas) {
            Caja caja = fila.caja();
            cierres.add(new CierreCaja(fila.id(), fila.fecha(),
                    caja, ventas.listarPorApertura(c, caja.getIdApertura())));
        }
        return cierres;
    }
}
