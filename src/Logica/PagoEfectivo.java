package Logica;

public class PagoEfectivo implements IMetodoPago {
    private double montoRecibido;
    private double cambio;
    private double totalAPagar;

    public PagoEfectivo(double montoRecibido, double totalAPagar) {
        this.montoRecibido = Venta.validarMonto(montoRecibido, "Monto recibido");
        fijarTotal(totalAPagar);
    }

    void fijarTotal(double totalAPagar) {
        this.totalAPagar = Venta.validarMonto(totalAPagar, "Total a pagar");
        cambio = 0;
    }

    @Override
    public boolean procesarPago() {
        if (montoRecibido < totalAPagar) {
            return false;
        }
        cambio = Venta.redondear(montoRecibido - totalAPagar);
        return true;
    }

    @Override
    public String obtenerTipo() { return "EFECTIVO"; }

    public double getMontoRecibido() { return montoRecibido; }
    public double getCambio() { return cambio; }
}
