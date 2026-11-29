package Logica;

public class Producto {
    private int idProducto;
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;

    public Producto(int idProducto, String codigo, String nombre, double precioUnitario, int stock) {
        this.idProducto = idProducto;
        this.codigo = Venta.texto(codigo, "Código de barras", 32);
        this.nombre = Venta.texto(nombre, "Nombre", 120);
        this.precioUnitario = Venta.validarMonto(precioUnitario, "Precio unitario");
        if (this.precioUnitario <= 0 || stock < 0) {
            throw new IllegalArgumentException("Indique un precio mayor a cero y un stock no negativo.");
        }
        this.stock = stock;
    }

    public boolean verificarStock(int cantidad) {
        return cantidad > 0 && cantidad <= stock;
    }

    public void descontarStock(int cantidad) {
        if (!verificarStock(cantidad)) {
            throw new IllegalArgumentException("Stock insuficiente para " + nombre + ". Disponible: " + stock + ".");
        }
        stock -= cantidad;
    }

    public int getIdProducto() { return idProducto; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getStock() { return stock; }
}
