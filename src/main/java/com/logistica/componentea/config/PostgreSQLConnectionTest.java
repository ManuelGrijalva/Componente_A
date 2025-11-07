package com.logistica.componentea.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Clase de comprobación de conexión a PostgreSQL. Se ejecuta al arranque
 * cuando el profile 'postgresql' está activo. Proporciona logs técnicos
 * para diagnóstico inicial.
 */
@Component
@Profile("postgresql")
@Order(1)
public class PostgreSQLConnectionTest implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PostgreSQLConnectionTest.class);

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Iniciando prueba de conexión PostgreSQL");
        logger.info("------------------------------------------------------------");

        try {
            logger.info("Obteniendo conexión del DataSource...");
            Connection connection = dataSource.getConnection();

            // Información básica de la conexión
            logger.info("Conexión establecida");
            logger.info("URL de conexión: {}", connection.getMetaData().getURL());
            logger.info("Usuario conectado: {}", connection.getMetaData().getUserName());

            // Metadata de la base de datos
            DatabaseMetaData metaData = connection.getMetaData();
            logger.info("Base de datos: {} versión {}", metaData.getDatabaseProductName(), metaData.getDatabaseProductVersion());
            logger.info("Driver JDBC: {} versión {}", metaData.getDriverName(), metaData.getDriverVersion());

            // Verificar si podemos ejecutar consultas
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT current_database(), current_user, version()");

            if (resultSet.next()) {
                logger.info("Base de datos actual: {}", resultSet.getString(1));
                logger.info("Usuario actual: {}", resultSet.getString(2));
                logger.info("Versión PostgreSQL: {}", resultSet.getString(3));
            }

            // Verificar esquemas disponibles
            logger.info("Esquemas disponibles:");
            ResultSet schemas = metaData.getSchemas();
            while (schemas.next()) {
                logger.info("  - {}", schemas.getString("TABLE_SCHEM"));
            }

            // Verificar tablas existentes
            logger.info("Tablas en la base de datos:");
            ResultSet tables = metaData.getTables(null, "public", "%", new String[]{"TABLE"});
            boolean hasTablas = false;
            while (tables.next()) {
                hasTablas = true;
                logger.info("  - {}", tables.getString("TABLE_NAME"));
            }

            if (!hasTablas) {
                logger.info("  - No se encontraron tablas (se crearán con Hibernate si corresponde)");
            }

            // Limpiar recursos
            resultSet.close();
            statement.close();
            connection.close();

            logger.info("------------------------------------------------------------");
            logger.info("Prueba de conexión completada");

        } catch (Exception e) {
            logger.error("Error en la conexión a PostgreSQL:");
            logger.error("Tipo de error: {}", e.getClass().getSimpleName());
            logger.error("Mensaje: {}", e.getMessage());
            logger.error("Causa raíz: {}", e.getCause() != null ? e.getCause().getMessage() : "No disponible");

            // Sugerencias de troubleshooting
            logger.error("Sugerencias de troubleshooting:");
            logger.error("  1. Verificar credenciales en application-postgresql.properties");
            logger.error("  2. Verificar espacios en blanco en username/password");
            logger.error("  3. Verificar conectividad de red hacia el servicio de base de datos");
            logger.error("  4. Verificar que el driver PostgreSQL está en el classpath");

            logger.error("------------------------------------------------------------");
            throw e;
        }
    }
}
