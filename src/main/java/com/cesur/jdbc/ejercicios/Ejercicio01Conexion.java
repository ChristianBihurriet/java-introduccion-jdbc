package com.cesur.jdbc.ejercicios;

public class Ejercicio01Conexion {

    private static final String URL = "jdbc:postgresql://localhost:5432/jdbc_demo";
    private static final String USER = "dam";
    private static final String PASSWORD = "dam123";

    public static void main(String[] args) {
        // Abre una Connection con DriverManager dentro de un try-with-resources.
        // Comprueba la conexión con isValid(5) y muestra el resultado.
        // Captura SQLException y muestra el mensaje del error.
        System.out.println("Completa el ejercicio de conexión.");
    }
}
