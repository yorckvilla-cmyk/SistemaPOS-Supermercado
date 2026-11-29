package Logica;

public class DescuentoMonto implements IDescuento {
    private double montoFijo;
    private String descripcion;

    public DescuentoMonto(double montoFijo, String descripcion) {
        this.montoFijo = Venta.validarMonto(montoFijo, "Monto de descuento");
        this.descripcion = Venta.texto(descripcion, "Descripción del descuento", 100);
    }

    @Override
    public double calcularDescuento(double subtotal) {
        return Math.min(montoFijo, Venta.validarMonto(subtotal, "Subtotal"));
    }

    public String getDescripcion() { return descripcion; }
}
