package com.cesur.jdbc.ejemplos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Ejemplo02Select {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        String sql = "SELECT * FROM productos ORDER BY id";

        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // El cursor empieza antes de la primera fila. next() avanza y
            // devuelve true si hay una fila que se puede leer.
            while (rs.next()) {
                long id = rs.getLong("id");
                String nombre = rs.getString("nombre");
                BigDecimal precio = rs.getBigDecimal("precio");
                int stock = rs.getInt("stock");
                long categoriaId = rs.getLong("categoria_id");

                System.out.printf("%d | %s | %s | stock %d | categoría %d%n",
                        id, nombre, precio, stock, categoriaId);
            }
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
