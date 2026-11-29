package Logica;

public class Cliente extends Persona {
    private String nit;
    private String razonSocial;

    public Cliente(int idPersona, String ci, String nombre, String nit, String razonSocial) {
        super(idPersona, ci, nombre);
        this.nit = Venta.texto(nit, "NIT", 25);
        this.razonSocial = Venta.texto(razonSocial, "Razón social", 120);
    }

    public String obtenerDatosFacturacion() {
        return razonSocial + " (NIT " + nit + ")";
    }

    public String getNit() { return nit; }
    public String getRazonSocial() { return razonSocial; }
}
