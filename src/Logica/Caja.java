package Logica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Caja {
    private int idCaja;
    private int numeroCaja;
    private double montoInicial;
    private boolean estadoAbierta;

    private int idApertura;
    private LocalDateTime fechaApertura;
    private Cajero cajeroApertura;
    private final List<Venta> ventas = new ArrayList<>();
    private CierreCaja cierre;

    public Caja(int idCaja, int numeroCaja, double montoInicial, boolean estadoAbierta) {
        this.idCaja = idCaja;
        this.numeroCaja = numeroCaja;
        this.montoInicial = Venta.validarMonto(montoInicial, "Monto inicial");
        this.estadoAbierta = estadoAbierta;
    }

    void abrir() {
        if (estadoAbierta) {
            throw new IllegalStateException("La caja ya está abierta.");
        }
        ventas.clear();
        cierre = null;
        estadoAbierta = true;
        fechaApertura = LocalDateTime.now().withNano(0);
    }

    CierreCaja cerrar() {
        if (!estadoAbierta) {
            throw new IllegalStateException("Abra la caja antes de cerrarla.");
        }
        cierre = new CierreCaja(0, LocalDateTime.now().withNano(0), this, ventas);
        estadoAbierta = false;
        return cierre;
    }

    public void agregarVenta(Venta venta) {
        if (!estadoAbierta) {
            throw new IllegalStateException("La caja está cerrada.");
        }
        ventas.add(venta);
    }

    public double calcularTotalCaja() {
        return Venta.redondear(montoInicial + ventas.stream()
                .filter(venta -> "EFECTIVO".equals(venta.getMetodoPago().obtenerTipo()))
                .mapToDouble(Venta::getTotalFinal).sum());
    }

    public void cargarApertura(int idApertura, LocalDateTime fechaApertura, Cajero cajeroApertura) {
        this.idApertura = idApertura;
        this.fechaApertura = fechaApertura;
        this.cajeroApertura = cajeroApertura;
    }

    public void cargarVentas(List<Venta> ventas) {
        this.ventas.clear();
        this.ventas.addAll(ventas);
    }

    public int getIdCaja() { return idCaja; }
    public int getNumeroCaja() { return numeroCaja; }
    public double getMontoInicial() { return montoInicial; }
    public void setMontoInicial(double montoInicial) { this.montoInicial = Venta.validarMonto(montoInicial, "Monto inicial"); }
    public boolean isEstadoAbierta() { return estadoAbierta; }
    public int getIdApertura() { return idApertura; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public Cajero getCajeroApertura() { return cajeroApertura; }
    public List<Venta> getVentas() { return List.copyOf(ventas); }
}
