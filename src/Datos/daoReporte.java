package Datos;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import Logica.Cajero;
import Logica.ReporteVentasCajero;

public class daoReporte {
    public ReporteVentasCajero generar(Cajero cajero, LocalDate inicio, LocalDate fin) throws SQLException {
        try (Connection c = new dConexion().conectar()) {
            return new ReporteVentasCajero(cajero, inicio, fin,
                    new daoVenta().listarPorCajero(c, cajero.getIdPersona(),
                            inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay()));
        }
    }
}
