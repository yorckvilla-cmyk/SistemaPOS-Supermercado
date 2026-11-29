package Logica;

import java.time.LocalDateTime;

public class Factura extends Comprobante {
    private String nitCliente;
    private String codigoControl;
    private String codigoAutorizacion;

    public Factura(int idComprobante, String numero, LocalDateTime fechaEmision, double montoTotal,
                   String nitCliente, String codigoControl, String codigoAutorizacion, String cuerpo) {
        super(idComprobante, numero, fechaEmision, montoTotal, cuerpo);
        this.nitCliente = nitCliente;
        this.codigoControl = codigoControl;
        this.codigoAutorizacion = codigoAutorizacion;
    }

    @Override
    public String generarFormatoTexto() {
        return formatear("FACTURA DE DEMOSTRACIÓN") + "NIT cliente: " + nitCliente
                + "\nCódigo de control: " + codigoControl + "\nAutorización: " + codigoAutorizacion
                + "\nSin validez fiscal.\n";
    }

    public String getNitCliente() { return nitCliente; }
    public String getCodigoControl() { return codigoControl; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
}
