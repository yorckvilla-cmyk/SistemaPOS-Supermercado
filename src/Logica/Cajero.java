package Logica;

public class Cajero extends Persona {
    private String codigoEmpleado;
    private String turno;
    private Caja caja;

    public Cajero(int idPersona, String ci, String nombre, String codigoEmpleado, String turno) {
        super(idPersona, ci, nombre);
        this.codigoEmpleado = Venta.texto(codigoEmpleado, "Código de empleado", 25);
        this.turno = Venta.texto(turno, "Turno", 30);
    }

    public void abrirCaja() {
        if (caja == null) {
            throw new IllegalStateException("Seleccione la caja antes de abrirla.");
        }
        caja.abrir();
    }

    public CierreCaja cerrarCaja() {
        if (caja == null) {
            throw new IllegalStateException("Seleccione la caja antes de cerrarla.");
        }
        return caja.cerrar();
    }

    public void setCaja(Caja caja) { this.caja = caja; }
    public String getCodigoEmpleado() { return codigoEmpleado; }
    public String getTurno() { return turno; }
}
