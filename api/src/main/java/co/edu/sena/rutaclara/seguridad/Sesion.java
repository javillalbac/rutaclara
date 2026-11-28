package co.edu.sena.rutaclara.seguridad;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import java.util.Arrays;

/** Usuario autenticado en la peticion actual. */
public record Sesion(int idUsuario, String nombre, String rol) {

    public static final String ATRIBUTO = "sesion";

    /** Lanza 403 si el rol del usuario no esta entre los permitidos. */
    public void exigirRol(String... roles) {
        if (!Arrays.asList(roles).contains(rol)) {
            throw ErrorNegocio.prohibido();
        }
    }

    public boolean esRepartidor() {
        return "REPARTIDOR".equals(rol);
    }
}
