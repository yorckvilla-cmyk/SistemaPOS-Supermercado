package Logica;

import java.time.LocalDateTime;

public class Ticket extends Comprobante {
    private String leyendaPie;

    public Ticket(int idComprobante, String numero, LocalDateTime fechaEmision, double montoTotal,
                  String leyendaPie, String cuerpo) {
        super(idComprobante, numero, fechaEmision, montoTotal, cuerpo);
        this.leyendaPie = leyendaPie;
    }

    @Override
    public String generarFormatoTexto() {
        return formatear("TICKET") + leyendaPie + "\n";
    }

    public String getLeyendaPie() { return leyendaPie; }
}
