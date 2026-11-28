package co.edu.sena.rutaclara.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Cliente destinatario de pedidos. El id es 0 mientras no se haya guardado. */
public record Cliente(int id, String nombre, String telefono, String correo, boolean autorizaDatos) {

    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L} .'-]{1,80}$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9]{10}$");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public Cliente {
        nombre = nombre == null ? "" : nombre.trim();
        telefono = telefono == null ? "" : telefono.trim();
        correo = correo == null || correo.isBlank() ? null : correo.trim();
    }

    /** Devuelve los errores de validacion; una lista vacia significa que los datos son validos. */
    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        if (!NOMBRE.matcher(nombre).matches()) {
            errores.add("El nombre es obligatorio, solo letras y maximo 80 caracteres.");
        }
        if (!TELEFONO.matcher(telefono).matches()) {
            errores.add("El telefono debe tener 10 digitos.");
        }
        if (correo != null && (correo.length() > 120 || !CORREO.matcher(correo).matches())) {
            errores.add("El correo no es valido.");
        }
        if (!autorizaDatos) {
            errores.add("Se requiere la autorizacion de datos personales.");
        }
        return errores;
    }
}
