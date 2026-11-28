# RutaClara

Sistema web para la trazabilidad de entregas de última milla. Proyecto formativo SENA, Análisis y Desarrollo de Software (ficha 3336117). Aprendiz: José Aníbal Villalba Cortés.

| Carpeta | Contenido | Evidencias |
|---|---|---|
| `base-datos/` | Script MySQL/MariaDB y usuario de desarrollo | GA6 |
| `modulos-java/` | `nucleo` (JDBC), `consola`, `web` (servlets y JSP) | GA7-AA2-EV01 y EV02 |
| `api/` | API REST con Spring Boot | GA7-AA3-EV01, AA5-EV03 |
| `web-react/` | Front-end con React | GA7-AA4-EV03 |
| `servicio-autenticacion/` | Registro e inicio de sesión | GA7-AA5-EV01 |
| `postman/` | Colecciones de pruebas | GA7-AA5-EV02 y EV04 |

## Requisitos
JDK 21, Maven 3.9, Node.js 20 o superior y MySQL 8 o MariaDB 11.

## Puesta en marcha
1. Cargar la base de datos (como administrador): `base-datos/entregas_ultima_milla.sql` y luego `base-datos/usuario_desarrollo.sql`.
   La aplicación usa el puerto **3399**; si su servidor usa otro, defina la variable `BD_URL`, por ejemplo `jdbc:mariadb://127.0.0.1:3306/entregas_um`.
2. API: `mvn -f api/pom.xml spring-boot:run` (puerto 8080).
3. Web: `cd web-react`, `npm install`, `npm run dev` (http://localhost:5173).
4. Servlets: `mvn -f modulos-java/pom.xml package` y copiar `modulos-java/web/target/rutaclara-web.war` en Tomcat 10.1.
5. Consola: `java -jar modulos-java/consola/target/consola-1.0.0.jar`.
6. Autenticación: `mvn -f servicio-autenticacion/pom.xml spring-boot:run` (puerto 8081, base H2 incluida).

Usuarios de demostración (solo desarrollo): `coordina@ejemplo.com` y `reparto1@ejemplo.com`, clave `demo1234`.

## Pruebas
- `mvn test` en `api`, `modulos-java` (requieren la base encendida) y `servicio-autenticacion`.
- `npm test` en `web-react`.
- Importar en Postman los archivos de `postman/` y ejecutar la colección completa en orden.

## Variables de entorno
`BD_URL`, `BD_USUARIO`, `BD_CLAVE`, `PUERTO`, `CLAVE_DEMO` (vacía para no asignar clave de demostración), `ORIGEN_WEB`, `VITE_API_URL`.

Todos los datos son ficticios. Los valores por defecto son solo para desarrollo local.
