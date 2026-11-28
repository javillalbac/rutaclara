package co.edu.sena.rutaclara.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Entrega conexiones JDBC. Los datos se leen de variables de entorno. */
public final class ConexionBd {

    static {
        // En un servidor web el controlador JDBC de WEB-INF/lib se debe cargar de forma explicita
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontro el controlador JDBC", e);
        }
    }

    private ConexionBd() {
    }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(
                leer("BD_URL", "jdbc:mariadb://127.0.0.1:3399/entregas_um"),
                leer("BD_USUARIO", "rutaclara"),
                leer("BD_CLAVE", "rutaclara_dev"));
    }

    private static String leer(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
