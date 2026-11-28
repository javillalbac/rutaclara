package co.edu.sena.autenticacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Expone el registro y el inicio de sesion. */
@RestController
@RequestMapping("/api")
public class ControladorCuentas {

    /** Reglas para crear una cuenta. */
    public record Registro(
            @NotBlank @Size(min = 4, max = 40)
            @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "solo letras, numeros, punto y guion") String usuario,
            @NotBlank @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres") String clave) { }

    /** Datos para ingresar. */
    public record Ingreso(@NotBlank @Size(max = 40) String usuario, @NotBlank @Size(max = 72) String clave) { }

    private final ServicioCuentas servicio;

    public ControladorCuentas(ServicioCuentas servicio) {
        this.servicio = servicio;
    }

    /** 201 si la cuenta se crea; 409 si el usuario ya existe. */
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(@Valid @RequestBody Registro datos) {
        servicio.registrar(datos.usuario(), datos.clave());
        return mensaje(HttpStatus.CREATED, "Usuario registrado correctamente");
    }

    /** 200 si las credenciales son correctas; 401 en caso contrario. */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> ingresar(@Valid @RequestBody Ingreso datos) {
        if (servicio.autenticar(datos.usuario(), datos.clave())) {
            return mensaje(HttpStatus.OK, "Autenticacion satisfactoria");
        }
        return mensaje(HttpStatus.UNAUTHORIZED, "Error en la autenticacion");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, String>> duplicado() {
        return mensaje(HttpStatus.CONFLICT, "El usuario ya existe");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalido(MethodArgumentNotValidException error) {
        var campo = error.getBindingResult().getFieldErrors().get(0);
        return mensaje(HttpStatus.BAD_REQUEST, campo.getField() + ": " + campo.getDefaultMessage());
    }

    private ResponseEntity<Map<String, String>> mensaje(HttpStatus estado, String texto) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", texto));
    }
}
