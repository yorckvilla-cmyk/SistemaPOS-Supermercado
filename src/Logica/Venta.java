package Logica;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Venta {
    private int idVenta;
    private LocalDateTime fechaHora;
    private double subtotal;
    private double totalDescuento;
    private double totalFinal;

    private final List<DetalleVenta> detalles = new ArrayList<>();
    private Cliente cliente;
    private Cajero cajero;
    private IDescuento descuento;
    private IMetodoPago metodoPago;
    private Comprobante comprobante;
    private boolean emitirFactura;

    public Venta(Cliente cliente, Cajero cajero) {
        this(0, LocalDateTime.now().withNano(0), cliente, cajero, 0, 0, 0, null);
    }

    public Venta(int idVenta, LocalDateTime fechaHora, Cliente cliente, Cajero cajero,
                 double subtotal, double totalDescuento, double totalFinal, IMetodoPago metodoPago) {
        this.idVenta = idVenta;
        this.fechaHora = Objects.requireNonNull(fechaHora);
        this.cliente = cliente;
        this.cajero = Objects.requireNonNull(cajero, "Seleccione un cajero.");
        this.subtotal = subtotal;
        this.totalDescuento = totalDescuento;
        this.totalFinal = totalFinal;
        this.metodoPago = metodoPago;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(Objects.requireNonNull(detalle));
    }

    public double calcularTotal() {
        subtotal = validarMonto(detalles.stream().mapToDouble(DetalleVenta::calcularSubtotal).sum(), "Subtotal");
        totalDescuento = descuento == null ? 0 : descuento.calcularDescuento(subtotal);
        totalFinal = redondear(subtotal - totalDescuento);
        return totalFinal;
    }

    public Comprobante emitirComprobante() {
        if (idVenta <= 0) {
            throw new IllegalStateException("Primero debe registrarse la venta.");
        }
        if (comprobante != null) {
            return comprobante;
        }
        String numero = String.format(Locale.ROOT, "%s-%06d", emitirFactura ? "F" : "T", idVenta);
        StringBuilder cuerpo = new StringBuilder();
        cuerpo.append("Cajero: ").append(cajero.getNombre()).append('\n');
        if (emitirFactura) {
            if (cliente == null) {
                throw new IllegalArgumentException("Seleccione un cliente para emitir factura.");
            }
            cuerpo.append("Razón social: ").append(cliente.getRazonSocial()).append('\n');
        }
        cuerpo.append("\nProducto | Cant. | P. unit. | Importe\n");
        for (DetalleVenta detalle : detalles) {
            cuerpo.append(detalle.getProducto().getNombre()).append(" | ").append(detalle.getCantidad())
                  .append(" | ").append(formatoMonto(detalle.getPrecioUnitario()))
                  .append(" | ").append(formatoMonto(detalle.getSubtotalLinea())).append('\n');
        }
        cuerpo.append("\nSubtotal: ").append(formatoMonto(subtotal))
              .append("\nDescuento: ").append(formatoMonto(totalDescuento))
              .append("\nPago: ").append(metodoPago.obtenerTipo()).append('\n');
        if (metodoPago instanceof PagoEfectivo efectivo) {
            cuerpo.append("Recibido: ").append(formatoMonto(efectivo.getMontoRecibido()))
                  .append("\nCambio: ").append(formatoMonto(efectivo.getCambio())).append('\n');
        }
        if (emitirFactura) {
            comprobante = new Factura(0, numero, fechaHora, totalFinal, cliente.getNit(),
                    "DEMO-" + idVenta, "DEMO", cuerpo.toString());
        } else {
            comprobante = new Ticket(0, numero, fechaHora, totalFinal, "Gracias por su compra.", cuerpo.toString());
        }
        return comprobante;
    }

    public void prepararRegistro() {
        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto.");
        }
        if (emitirFactura && cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente para emitir factura.");
        }
        if (metodoPago == null) {
            throw new IllegalArgumentException("Seleccione un método de pago.");
        }
        calcularTotal();
        if (metodoPago instanceof PagoEfectivo efectivo) {
            efectivo.fijarTotal(totalFinal);
            if (!efectivo.procesarPago()) {
                throw new IllegalArgumentException("El efectivo recibido es menor al total de la venta.");
            }
        } else if (!metodoPago.procesarPago()) {
            throw new IllegalArgumentException("Revise los datos del pago. La tarjeta requiere cuatro dígitos.");
        }
    }

    static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Complete el campo " + campo + ".");
        }
        String limpio = valor.strip();
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + " admite hasta " + maximo + " caracteres.");
        }
        return limpio;
    }

    static double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double validarMonto(double valor, String campo) {
        if (!Double.isFinite(valor) || valor < 0 || valor > 999999999.99) {
            throw new IllegalArgumentException(campo + " debe ser un monto entre 0 y 999999999,99.");
        }
        return redondear(valor);
    }

    public static String formatoMonto(double valor) {
        return String.format(Locale.ROOT, "Bs %.2f", valor);
    }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
        comprobante = null;
    }
    void fijarFechaRegistro(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public double getSubtotal() { return subtotal; }
    public double getTotalDescuento() { return totalDescuento; }
    public double getTotalFinal() { return totalFinal; }
    public Cliente getCliente() { return cliente; }
    public Cajero getCajero() { return cajero; }
    public IMetodoPago getMetodoPago() { return metodoPago; }
    public List<DetalleVenta> getDetalles() { return List.copyOf(detalles); }
    public void setDescuento(IDescuento descuento) { this.descuento = descuento; }
    public void setMetodoPago(IMetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public void setEmitirFactura(boolean emitirFactura) { this.emitirFactura = emitirFactura; }
}
