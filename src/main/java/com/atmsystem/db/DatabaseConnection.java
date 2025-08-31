package com.atmsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Host: buchnuzaiyzyqc40ihwq-mysql.services.clever-cloud.com
    // Database Name: buchnuzaiyzyqc40ihwq
    // User: u7ngonyfx4stzfru
    // Password: cqP5kwdOrfPpi9thRfpg
    // Port: 3306

    private static final String DB_HOST = System.getenv("MYSQL_ADDON_HOST");
    private static final String DB_PORT = System.getenv("MYSQL_ADDON_PORT");
    private static final String DB_USER = System.getenv("MYSQL_ADDON_USER");
    private static final String DB_PASSWORD = System.getenv("MYSQL_ADDON_PASSWORD");
    private static final String DB_NAME = System.getenv("MYSQL_ADDON_DB");

    // Construye la URL de conexión usando las variables de entorno
    private static final String URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";


    public static Connection getConnection() throws SQLException {
        if (DB_HOST == null || DB_PORT == null || DB_USER == null || DB_PASSWORD == null || DB_NAME == null) {
            System.err.println("Error: Las variables de entorno de Clever Cloud no están configuradas.");
            throw new SQLException("Credenciales de base de datos no encontradas. Asegúrate de configurar las variables de entorno.");
        }
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }
}
