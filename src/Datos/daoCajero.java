package Datos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import Logica.Cajero;

public class daoCajero {
    private final dConexion conexion = new dConexion();

    static Cajero leer(ResultSet rs) throws SQLException {
        return new Cajero(rs.getInt("id_cajero"), rs.getString("ci_cajero"), rs.getString("nombre_cajero"),
                rs.getString("codigo_empleado"), rs.getString("turno"));
    }

    private static final String CAMPOS = """
            SELECT id_cajero, ci AS ci_cajero, nombre AS nombre_cajero, codigo_empleado, turno
            FROM cajero
            """;

    public List<Cajero> listar(String buscar, boolean incluirInactivos) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.listar(c, CAMPOS + """
                    WHERE (activo=1 OR ?=1) AND LOCATE(?, CONCAT_WS(' ', ci, nombre, codigo_empleado, turno))>0
                    ORDER BY nombre, id_cajero
                    """, daoCajero::leer, incluirInactivos, buscar.strip());
        }
    }

    public Cajero buscarActivo(Connection c, int id) throws SQLException {
        return dConsultas.listar(c, CAMPOS + " WHERE id_cajero=? AND activo=1 FOR UPDATE",
                daoCajero::leer, id).stream().findFirst().orElse(null);
    }

    public int insertar(Cajero cajero) throws SQLException {
        try (Connection c = conexion.conectar()) {
            return dConsultas.insertar(c, "INSERT INTO cajero (ci,nombre,codigo_empleado,turno) VALUES (?,?,?,?)",
                    cajero.getCi(), cajero.getNombre(), cajero.getCodigoEmpleado(), cajero.getTurno());
        }
    }

    public void actualizar(Cajero cajero) throws SQLException {
        try (Connection c = conexion.conectar()) {
            dConsultas.actualizar(c, """
                    UPDATE cajero SET ci=?,nombre=?,codigo_empleado=?,turno=? WHERE id_cajero=? AND activo=1
                    """, cajero.getCi(), cajero.getNombre(), cajero.getCodigoEmpleado(), cajero.getTurno(), cajero.getIdPersona());
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = conexion.conectar()) {
            dConsultas.actualizar(c, "UPDATE cajero SET activo=0 WHERE id_cajero=?", id);
        }
    }
}
