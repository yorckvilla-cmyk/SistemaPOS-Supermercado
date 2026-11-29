package Logica;

import java.time.LocalDate;
import java.util.List;

public class ReporteVentasCajero implements IImprimible {
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int cantidadVentas;
    private double montoTotalVendido;

    private final Cajero cajero;
    private final List<Venta> ventas;

    public ReporteVentasCajero(Cajero cajero, LocalDate fechaInicio, LocalDate fechaFin, List<Venta> ventas) {
        this.cajero = cajero;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.ventas = List.copyOf(ventas);
        calcularTotalPorCajero();
    }

    public double calcularTotalPorCajero() {
        cantidadVentas = ventas.size();
        montoTotalVendido = Venta.redondear(ventas.stream().mapToDouble(Venta::getTotalFinal).sum());
        return montoTotalVendido;
    }

    @Override
    public String generarFormatoTexto() {
        StringBuilder texto = new StringBuilder("REPORTE DE VENTAS POR CAJERO\n");
        texto.append(cajero.obtenerDatos()).append(" / ").append(cajero.getCodigoEmpleado())
             .append("\nDel ").append(fechaInicio).append(" al ").append(fechaFin)
             .append("\n\nNº venta | Fecha y hora | Pago | Total\n");
        for (Venta venta : ventas) {
            texto.append(venta.getIdVenta()).append(" | ").append(venta.getFechaHora().toString().replace('T', ' '))
                 .append(" | ").append(venta.getMetodoPago().obtenerTipo()).append(" | ")
                 .append(Venta.formatoMonto(venta.getTotalFinal())).append('\n');
        }
        texto.append("\nCantidad de ventas: ").append(cantidadVentas)
             .append("\nMonto total vendido: ").append(Venta.formatoMonto(montoTotalVendido)).append('\n');
        return texto.toString();
    }

    public List<Venta> getVentas() { return ventas; }
    public int getCantidadVentas() { return cantidadVentas; }
    public double getMontoTotalVendido() { return montoTotalVendido; }
}
