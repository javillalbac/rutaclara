package co.edu.sena.rutaclara.datos;

/** Error de acceso a datos con un mensaje apto para el usuario. */
public class DatosException extends Exception {

    private static final long serialVersionUID = 1L;

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
