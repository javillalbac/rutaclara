package co.edu.sena.rutaclara.comun;

import org.springframework.http.HttpStatus;

/** Error esperado de una regla de negocio; lleva el codigo HTTP que se debe devolver. */
public class ErrorNegocio extends RuntimeException {

    private final HttpStatus estado;

    public ErrorNegocio(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public static ErrorNegocio noEncontrado(String mensaje) {
        return new ErrorNegocio(HttpStatus.NOT_FOUND, mensaje);
    }

    public static ErrorNegocio conflicto(String mensaje) {
        return new ErrorNegocio(HttpStatus.CONFLICT, mensaje);
    }

    public static ErrorNegocio prohibido() {
        return new ErrorNegocio(HttpStatus.FORBIDDEN, "No tiene permiso para esta operacion");
    }
}
