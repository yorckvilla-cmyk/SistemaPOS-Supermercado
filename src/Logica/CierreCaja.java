package Logica;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CierreCaja implements IImprimible {
    private int idCierre;
    private LocalDateTime fechaCierre;
    private double totalEfectivo;
    private double totalTarjeta;
    private double totalQR;
    private double totalGeneral;

    private final Caja caja;
    private final List<Venta> ventas;

    public CierreCaja(int idCierre, LocalDateTime fechaCierre, Caja caja, List<Venta> ventas) {
        this.idCierre = idCierre;
        this.fechaCierre = fechaCierre;
        this.caja = caja;
        this.ventas = List.copyOf(ventas);
        calcularArqueo();
    }

    public double calcularArqueo() {
        totalEfectivo = sumar("EFECTIVO");
        totalTarjeta = sumar("TARJETA");
        totalQR = sumar("QR");
        totalGeneral = Venta.redondear(totalEfectivo + totalTarjeta + totalQR);
        return totalGeneral;
    }

    private double sumar(String tipo) {
        return Venta.redondear(ventas.stream()
                .filter(venta -> tipo.equals(venta.getMetodoPago().obtenerTipo()))
                .mapToDouble(Venta::getTotalFinal).sum());
    }

    @Override
    public String generarFormatoTexto() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return (idCierre == 0 ? "VISTA PREVIA DE ARQUEO" : "CIERRE DE CAJA Nº " + idCierre)
                + "\nCaja Nº " + caja.getNumeroCaja()
                + "\nApertura: " + caja.getFechaApertura().format(formato)
                + "\nCierre: " + fechaCierre.format(formato)
                + "\nCantidad de ventas: " + ventas.size()
                + "\n\nMonto inicial: " + Venta.formatoMonto(caja.getMontoInicial())
                + "\nVentas en efectivo: " + Venta.formatoMonto(totalEfectivo)
                + "\nVentas con tarjeta: " + Venta.formatoMonto(totalTarjeta)
                + "\nVentas por QR: " + Venta.formatoMonto(totalQR)
                + "\nTotal de ventas: " + Venta.formatoMonto(totalGeneral)
                + "\nEfectivo esperado en caja: " + Venta.formatoMonto(getEfectivoEsperado()) + "\n";
    }

    public int getIdCierre() { return idCierre; }
    public void setIdCierre(int idCierre) { this.idCierre = idCierre; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public double getTotalEfectivo() { return totalEfectivo; }
    public double getTotalTarjeta() { return totalTarjeta; }
    public double getTotalQR() { return totalQR; }
    public double getTotalGeneral() { return totalGeneral; }
    public double getEfectivoEsperado() { return Venta.redondear(caja.getMontoInicial() + totalEfectivo); }
}
