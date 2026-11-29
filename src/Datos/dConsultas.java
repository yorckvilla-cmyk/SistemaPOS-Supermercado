package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

final class dConsultas {
    private dConsultas() {}

    @FunctionalInterface
    interface Lectura<T> {
        T obtener(ResultSet fila) throws SQLException;
    }

    static <T> List<T> listar(Connection c, String sql, Lectura<T> lectura, Object... valores)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            vincular(ps, valores);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> resultado = new ArrayList<>();
                while (rs.next()) {
                    resultado.add(lectura.obtener(rs));
                }
                return resultado;
            }
        }
    }

    static int actualizar(Connection c, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            vincular(ps, valores);
            return ps.executeUpdate();
        }
    }

    static int insertar(Connection c, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            vincular(ps, valores);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base de datos no devolvió la clave generada.");
                }
                return claves.getInt(1);
            }
        }
    }

    private static void vincular(PreparedStatement ps, Object[] valores) throws SQLException {
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
    }
}
