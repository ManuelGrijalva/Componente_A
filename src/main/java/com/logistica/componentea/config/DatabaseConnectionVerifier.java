package com.logistica.componentea.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Verificador automático de conexión a PostgreSQL (Railway profile).
 * Ejecuta comprobaciones al arranque para validar la conectividad y
 * recopilar información básica de la base de datos.
 *
 * Mantener solo mensajes de diagnóstico técnicos y reproducibles.
 */
@Component
@Slf4j
@Profile("postgresql")
public class DatabaseConnectionVerifier implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Override
    public void run(String... args) throws Exception {
        log.info("--- Inicio verificación de conexión PostgreSQL ({}) ---", activeProfile);

        // Información de configuración
        log.info("Profile activo: {}", activeProfile);
        log.info("URL de conexión: {}", datasourceUrl);
        log.info("Usuario configurado: {}", datasourceUsername);

        try (Connection conn = dataSource.getConnection()) {
            log.info("Conexión establecida correctamente");

            // Información de la base de datos
            DatabaseMetaData metaData = conn.getMetaData();
            log.info("Base de datos: {}", metaData.getDatabaseProductName());
            log.info("Versión: {}", metaData.getDatabaseProductVersion());
            log.info("Driver: {} {}", metaData.getDriverName(), metaData.getDriverVersion());
            log.info("URL conectada: {}", metaData.getURL());
            log.info("Usuario conectado: {}", metaData.getUserName());

            // Verificar que podemos ejecutar consultas
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT version(), current_database(), current_user, now()");
                if (rs.next()) {
                    log.info("PostgreSQL version: {}", rs.getString(1));
                    log.info("Base de datos actual: {}", rs.getString(2));
                    log.info("Usuario actual: {}", rs.getString(3));
                    log.info("Timestamp servidor: {}", rs.getString(4));
                }
            }

            // Verificar esquemas disponibles
            try (ResultSet schemas = metaData.getSchemas()) {
                log.info("Esquemas disponibles:");
                while (schemas.next()) {
                    String schemaName = schemas.getString("TABLE_SCHEM");
                    log.info("  - {}", schemaName);
                }
            }

            // Verificar tablas existentes (si las hay)
            try (ResultSet tables = metaData.getTables(null, "public", null, new String[]{"TABLE"})) {
                log.info("Tablas en esquema public:");
                boolean hasTables = false;
                while (tables.next()) {
                    hasTables = true;
                    String tableName = tables.getString("TABLE_NAME");
                    log.info("  - {}", tableName);
                }
                if (!hasTables) {
                    log.info("  - No se encontraron tablas (se crearán con Hibernate DDL si corresponde)");
                }
            }

            log.info("--- Verificación completada ---");

        } catch (Exception e) {
            log.error("--- Error de conexión a PostgreSQL ---");
            log.error("Mensaje: {}", e.getMessage());
            log.error("Tipo de error: {}", e.getClass().getSimpleName());

            // Diagnóstico específico según el tipo de error
            String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (errorMsg.contains("password authentication failed")) {
                log.error("Diagnóstico: error de autenticación. Verificar credenciales y caracteres no deseados.");
                log.error("URL: {}", datasourceUrl);
            } else if (errorMsg.contains("connection refused") || errorMsg.contains("timeout")) {
                log.error("Diagnóstico: error de conectividad. Verificar host/puerto y estado de red.");
                log.error("URL: {}", datasourceUrl);
            } else if (errorMsg.contains("ssl")) {
                log.error("Diagnóstico: posible error de configuración SSL en la conexión");
                log.error("URL: {}", datasourceUrl);
            }

            log.debug("Stack trace:", e);
            throw new RuntimeException("Fallo de conexión a PostgreSQL", e);
        }
    }
}
