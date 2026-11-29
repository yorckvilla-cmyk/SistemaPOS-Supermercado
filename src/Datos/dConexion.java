package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dConexion {
    private static final String URL = "jdbc:mysql://localhost:3306/supermercado_pos"
            + "?connectTimeout=4000&socketTimeout=12000&allowPublicKeyRetrieval=true";

    public Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Vincule mysql-connector-j en el proyecto.", "08001", e);
        }
        return DriverManager.getConnection(
                System.getProperty("pos.db.url", URL),
                System.getProperty("pos.db.usuario", "root"),
                System.getProperty("pos.db.clave", ""));
    }

    @FunctionalInterface
    public interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    public <T> T transaccion(Operacion<T> operacion) throws SQLException {
        try (Connection conexion = conectar()) {
            conexion.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        }
    }
}
