package com.cesur.jdbc.ejemplos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Ejemplo03SelectParametros {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Cada ? marca un valor. Los índices empiezan en 1 y siguen
            // el orden en que aparecen los marcadores en la consulta.
            String sql = "SELECT * FROM productos WHERE id = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setLong(1, 1L);
                System.out.println("Búsqueda por ID 1");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println(rs.getString("nombre"));
                    } else {
                        System.out.println("No existe un producto con ID 1.");
                    }
                }
            }

            // El marcador de un String se escribe sin comillas en el SQL.
            // JDBC vincula el valor sin hacer una sustitución textual:
            // PreparedStatement separa valores e instrucciones SQL y así
            // previene la inyección SQL a través de los valores parametrizados.
            sql = "SELECT * FROM productos WHERE nombre = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, "Teclado");
                System.out.println("Búsqueda por nombre Teclado");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.printf("%d | %s | %s | stock %d%n",
                                rs.getLong("id"), rs.getString("nombre"),
                                rs.getBigDecimal("precio"), rs.getInt("stock"));
                    }
                }
            }

            sql = """
                    SELECT * FROM productos
                    WHERE precio <= ? AND stock >= ?
                    """;
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setBigDecimal(1, new BigDecimal("80.00"));
                ps.setInt(2, 10);
                System.out.println("Precio máximo 80.00 y stock mínimo 10");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.printf("%d | %s | %s | stock %d%n",
                                rs.getLong("id"), rs.getString("nombre"),
                                rs.getBigDecimal("precio"), rs.getInt("stock"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
