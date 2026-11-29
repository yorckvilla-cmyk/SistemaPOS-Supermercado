package Logica;

public class PagoQR implements IMetodoPago {
    private String codigoTransaccion;
    private String bancoOrigen;

    public PagoQR(String codigoTransaccion, String bancoOrigen) {
        this.codigoTransaccion = Venta.texto(codigoTransaccion, "Código de transacción QR", 64);
        this.bancoOrigen = Venta.texto(bancoOrigen, "Banco de origen", 60);
    }

    @Override
    public boolean procesarPago() { return !codigoTransaccion.isBlank() && !bancoOrigen.isBlank(); }

    @Override
    public String obtenerTipo() { return "QR"; }

    public String getCodigoTransaccion() { return codigoTransaccion; }
    public String getBancoOrigen() { return bancoOrigen; }
}
