package Logica;

public class PagoTarjeta implements IMetodoPago {
    private String ultimos4Digitos;
    private String tipoTarjeta;
    private String numeroAutorizacion;

    public PagoTarjeta(String ultimos4Digitos, String tipoTarjeta, String numeroAutorizacion) {
        this.ultimos4Digitos = Venta.texto(ultimos4Digitos, "Últimos cuatro dígitos", 4);
        this.tipoTarjeta = Venta.texto(tipoTarjeta, "Tipo de tarjeta", 30);
        this.numeroAutorizacion = Venta.texto(numeroAutorizacion, "Autorización de tarjeta", 64);
    }

    @Override
    public boolean procesarPago() { return ultimos4Digitos.matches("[0-9]{4}"); }

    @Override
    public String obtenerTipo() { return "TARJETA"; }

    public String getUltimos4Digitos() { return ultimos4Digitos; }
    public String getTipoTarjeta() { return tipoTarjeta; }
    public String getNumeroAutorizacion() { return numeroAutorizacion; }
}
