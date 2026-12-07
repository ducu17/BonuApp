package com.bonuapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Detecta automáticamente si corre en Windows (desarrollo local) o Linux/Docker (Hostinger)
    private static final boolean ES_WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");
    private static final String HOST_Y_PUERTO = ES_WINDOWS ? "127.0.0.1:3307" : "bonuapp-db:3306";

    private static final String URL = "jdbc:mysql://" + HOST_Y_PUERTO + "/bonuapp?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota";
    private static final String USER = "root";
    private static final String PASSWORD = "BonuApp2026!";
    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                System.err.println("Error: Driver JDBC no encontrado. " + e.getMessage());
            }
        }
        return connection;
    }
}