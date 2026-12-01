package com.cesur.jdbc.ejercicios;

public class Ejercicio02BuscarPorStock {

    private static final String URL = "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        int stockMinimo = 10;

        // Escribe un SELECT que filtre por stock mínimo y ordene por id.
        // Usa un marcador ? y vincula stockMinimo con setInt().
        // Ejecuta el PreparedStatement con executeQuery() y recorre el ResultSet.
        // Muestra el nombre, el precio como BigDecimal y el stock de cada producto.
        // Usa try-with-resources para Connection, PreparedStatement y ResultSet.
        // Captura SQLException y muestra el mensaje del error.
        // Con los datos iniciales deben salir Teclado, Raton y Auriculares.
        // Prueba también con 21 como stock mínimo. Con los datos iniciales no habrá filas.
        System.out.println("Completa la búsqueda de productos con stock mínimo de " + stockMinimo + ".");
    }
}
