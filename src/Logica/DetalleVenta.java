package Logica;

import java.util.Objects;

public class DetalleVenta {
    private int idDetalle;
    private int cantidad;
    private double precioUnitario;
    private double subtotalLinea;
    private Producto producto;

    public DetalleVenta(Producto producto, int cantidad) {
        this(0, producto, cantidad, producto.getPrecioUnitario());
    }

    public DetalleVenta(int idDetalle, Producto producto, int cantidad, double precioUnitario) {
        this.idDetalle = idDetalle;
        this.producto = Objects.requireNonNull(producto);
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
        this.precioUnitario = Venta.validarMonto(precioUnitario, "Precio unitario");
        calcularSubtotal();
    }

    public double calcularSubtotal() {
        subtotalLinea = Venta.validarMonto(cantidad * precioUnitario, "Subtotal de línea");
        return subtotalLinea;
    }

    public Producto getProducto() { return producto; }
    public int getIdDetalle() { return idDetalle; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotalLinea() { return subtotalLinea; }
}
