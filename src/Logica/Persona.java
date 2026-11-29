package Logica;

public abstract class Persona {
    protected int idPersona;
    protected String ci;
    protected String nombre;

    protected Persona(int idPersona, String ci, String nombre) {
        this.idPersona = idPersona;
        this.ci = Venta.texto(ci, "CI", 25);
        this.nombre = Venta.texto(nombre, "Nombre", 100);
    }

    public String obtenerDatos() {
        return nombre + " (CI " + ci + ")";
    }

    public int getIdPersona() { return idPersona; }
    public String getCi() { return ci; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() { return nombre; }
}
