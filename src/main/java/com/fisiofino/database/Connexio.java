package com.fisiofino.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/****AQUESTA CLASSE DEFINEIX LA CONNEXIÓ I EL DATASOURCE */

public class Connexio {

    private static HikariDataSource dataSource;

    public static void iniciaConnexio() throws IOException {
        Properties p = new Properties();
        Path rutaProps = Path.of("src", "main", "resources", "conn.properties");
        
        try (BufferedReader lector = Files.newBufferedReader(rutaProps)) {
            p.load(lector);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(p.getProperty("DB_URL"));
        config.setUsername(p.getProperty("DB_USER"));
        config.setPassword(p.getProperty("DB_PASSWORD"));
        config.setMaximumPoolSize(Integer.parseInt(p.getProperty("DB_MAX_POOL", "4")));

        dataSource = new HikariDataSource(config);
        System.out.println("Pool de conexiones inicializado correctamente.");
    } 

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("El DataSource no está inicializado.");
        }
        return dataSource.getConnection();
    }

    public static void tancaConnexio() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Pool de conexiones cerrado.");
        }
    }  
}