package com.cesur.jdbc.ejemplos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Ejemplo04Insert {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        // PostgreSQL genera el ID porque la columna es de identidad.
        String sql = """
                INSERT INTO productos (nombre, precio, stock, categoria_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "Microfono");
            ps.setBigDecimal(2, new BigDecimal("59.99"));
            ps.setInt(3, 12);
            // La categoría Audio tiene ID 3 en los datos iniciales.
            ps.setLong(4, 3L);

            int filasAfectadas = ps.executeUpdate();
            System.out.printf("Filas insertadas: %d%n", filasAfectadas);
            System.out.println("Comprueba el registro en DBeaver. Cada ejecución inserta otro Microfono.");
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
