package com.cesur.jdbc.ejemplos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Ejemplo06Delete {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, 5L);

            // Una segunda ejecución normalmente afecta a cero filas:
            // el producto ya se eliminó en la primera ejecución.
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.printf("El producto con ID 5 existía y se ha eliminado. Filas afectadas: %d%n",
                        filasAfectadas);
            } else {
                System.out.println("No existía un producto con ID 5. Filas afectadas: 0");
            }
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
