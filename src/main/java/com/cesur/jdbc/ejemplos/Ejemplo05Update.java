package com.cesur.jdbc.ejemplos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Ejemplo05Update {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        String sql = """
                UPDATE productos
                SET precio = ?
                WHERE id = ?
                """;

        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBigDecimal(1, new BigDecimal("55.00"));
            ps.setLong(2, 1L);

            // Cero filas afectadas indica que ningún producto coincide con el ID.
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.printf("Producto con ID 1 encontrado y actualizado. Filas afectadas: %d%n",
                        filasAfectadas);
            } else {
                System.out.println("No se encontró el producto con ID 1. Filas afectadas: 0");
            }
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
