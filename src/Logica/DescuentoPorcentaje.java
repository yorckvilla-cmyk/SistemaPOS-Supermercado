package Logica;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DescuentoPorcentaje implements IDescuento {
    private double porcentaje;
    private String descripcion;

    public DescuentoPorcentaje(double porcentaje, String descripcion) {
        if (!Double.isFinite(porcentaje) || porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100.");
        }
        this.porcentaje = porcentaje;
        this.descripcion = Venta.texto(descripcion, "Descripción del descuento", 100);
    }

    @Override
    public double calcularDescuento(double subtotal) {
        return BigDecimal.valueOf(Venta.validarMonto(subtotal, "Subtotal"))
                .multiply(BigDecimal.valueOf(porcentaje)).movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public String getDescripcion() { return descripcion; }
}
