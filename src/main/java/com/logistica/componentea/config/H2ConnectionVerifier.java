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
 * Verificador automático de conexión para H2 (profile 'h2').
 * Ejecuta comprobaciones al arranque para validar la base de datos en memoria y
 * recopilar información mínima para diagnóstico.
 */
@Component
@Slf4j
@Profile("h2")
public class H2ConnectionVerifier implements CommandLineRunner {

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
        log.info("--- Inicio verificación de conexión H2 ({}) ---", activeProfile);

        // Información de configuración
        log.info("Profile activo: {}", activeProfile);
        log.info("URL de conexión: {}", datasourceUrl);
        log.info("Usuario configurado: {}", datasourceUsername);
        log.info("Tipo: base de datos en memoria (H2)");

        try (Connection conn = dataSource.getConnection()) {
            log.info("Conexión H2 establecida correctamente");

            // Información de la base de datos
            DatabaseMetaData metaData = conn.getMetaData();
            log.info("Base de datos: {}", metaData.getDatabaseProductName());
            log.info("Versión: {}", metaData.getDatabaseProductVersion());
            log.info("Driver: {} {}", metaData.getDriverName(), metaData.getDriverVersion());
            log.info("URL conectada: {}", metaData.getURL());
            log.info("Usuario conectado: {}", metaData.getUserName());

            // Verificar que podemos ejecutar consultas (sintaxis H2)
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT USER(), NOW()");
                if (rs.next()) {
                    log.info("Usuario actual: {}", rs.getString(1));
                    log.info("Timestamp actual: {}", rs.getString(2));
                }
            }

            // Verificar tablas creadas por Hibernate
            try (ResultSet tables = metaData.getTables(null, "PUBLIC", null, new String[]{"TABLE"})) {
                log.info("Tablas en esquema H2:");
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

            // Contar registros en tablas principales
            try (Statement stmt = conn.createStatement()) {
                String[] tablas = {"PROYECTOS", "RECURSOS", "CLIENTES", "PEDIDOS"};
                for (String tabla : tablas) {
                    try {
                        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tabla);
                        if (rs.next()) {
                            int count = rs.getInt(1);
                            log.info("Tabla {}: {} registros", tabla, count);
                        }
                    } catch (Exception e) {
                        log.info("Tabla {}: no existe o no es accesible", tabla);
                    }
                }
            }

            log.info("--- Verificación H2 completada ---");
            log.info("Información: H2 console disponible si está habilitado por configuración");

        } catch (Exception e) {
            log.error("--- Error de conexión a H2 ---");
            log.error("Mensaje: {}", e.getMessage());
            log.error("Tipo de error: {}", e.getClass().getSimpleName());

            log.debug("Stack trace:", e);
            throw new RuntimeException("Fallo de conexión a H2", e);
        }
    }
}
