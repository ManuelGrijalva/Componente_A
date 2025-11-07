# Componente A — Servicio de Clientes y Pedidos

Descripción
-----------
Microservicio responsable de la gestión de clientes y pedidos. Implementado con Spring Boot y JPA. Diseñado para ejecutarse en perfiles `dev` (H2) y `prod` (MariaDB/Railway).

Puertos y perfiles
------------------
- Puerto por defecto: 8080
- Perfiles disponibles: `dev`, `h2`, `prod`, `railway`, `docker`

Instalación y ejecución
-----------------------
1. Compilar:

    ```bash
    cd "Componente A"
    mvn clean package -DskipTests
    ```

2. Ejecutar en perfil local (H2):

    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=h2
    ```

3. Ejecutar en producción (MariaDB / Railway):

    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=postgresql
    ```

Endpoints principales
---------------------
- `GET /api/v1/clientes`
- `POST /api/v1/clientes`
- `GET /api/v1/clientes/{id}`
- `GET /api/v1/pedidos`
- `POST /api/v1/pedidos`
- `GET /api/v1/pedidos/{id}`

Documentación API
-----------------
OpenAPI/Swagger disponible cuando la aplicación está en ejecución:
- `http://localhost:8080/swagger-ui.html`

Configuración de base de datos
------------------------------
Archivos de configuración: `src/main/resources/application*.properties`.
No modificar credenciales embebidas destinadas a entornos de CI/CD o Railway.

Contacto
--------
Mantenimiento: equipo interno de desarrollo
