package Logica;

import java.time.LocalDateTime;

public abstract class Comprobante implements IImprimible {
    protected int idComprobante;
    protected String numero;
    protected LocalDateTime fechaEmision;
    protected double montoTotal;
    private final String cuerpo;

    protected Comprobante(int idComprobante, String numero, LocalDateTime fechaEmision,
                          double montoTotal, String cuerpo) {
        this.idComprobante = idComprobante;
        this.numero = numero;
        this.fechaEmision = fechaEmision;
        this.montoTotal = montoTotal;
        this.cuerpo = cuerpo;
    }

    protected String formatear(String encabezado) {
        return encabezado + " " + numero + "\nFecha: " + fechaEmision.toString().replace('T', ' ')
                + "\n" + cuerpo + "Total: " + Venta.formatoMonto(montoTotal) + "\n";
    }

    @Override
    public abstract String generarFormatoTexto();

    public int getIdComprobante() { return idComprobante; }
    public void setIdComprobante(int idComprobante) { this.idComprobante = idComprobante; }
    public String getNumero() { return numero; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public double getMontoTotal() { return montoTotal; }
}
