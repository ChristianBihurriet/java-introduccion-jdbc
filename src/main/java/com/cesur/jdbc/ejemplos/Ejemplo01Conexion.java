package com.cesur.jdbc.ejemplos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Ejemplo01Conexion {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        // La conexión se cierra al salir del bloque, incluso si hay un error.
        try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // El tiempo máximo de espera de isValid se expresa en segundos.
            if (cn.isValid(5)) {
                System.out.println("Conexión válida.");
            } else {
                System.out.println("La conexión no es válida.");
            }
        } catch (SQLException e) {
            System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
        }
    }
}
