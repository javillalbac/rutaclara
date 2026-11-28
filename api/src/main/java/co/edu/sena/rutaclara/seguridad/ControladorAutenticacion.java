package co.edu.sena.rutaclara.seguridad;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Inicio y cierre de sesion. */
@RestController
@RequestMapping("/api/auth")
public class ControladorAutenticacion {

    /** Datos que envia el cliente para ingresar. */
    public record Credenciales(
            @NotBlank @Email String correo,
            @NotBlank @Size(max = 72) String clave) { }

    private record Fila(int id, String nombre, String rol, String hash) { }

    private final JdbcClient bd;
    private final PasswordEncoder codificador;
    private final ServicioSesiones sesiones;

    public ControladorAutenticacion(JdbcClient bd, PasswordEncoder codificador, ServicioSesiones sesiones) {
        this.bd = bd;
        this.codificador = codificador;
        this.sesiones = sesiones;
    }

    @PostMapping("/login")
    public Map<String, Object> ingresar(@Valid @RequestBody Credenciales credenciales) {
        Fila fila = bd.sql("""
                SELECT u.id_usuario AS id, u.nombre, r.nombre AS rol, u.clave_hash AS hash
                  FROM usuario u JOIN rol r ON r.id_rol = u.id_rol
                 WHERE u.correo = ? AND u.activo""")
                .param(credenciales.correo())
                .query(Fila.class)
                .optional()
                .filter(f -> codificador.matches(credenciales.clave(), f.hash()))
                // El mismo mensaje para correo o clave errados: no revela que cuentas existen
                .orElseThrow(() -> new ErrorNegocio(HttpStatus.UNAUTHORIZED, "Error en la autenticacion"));
        Sesion sesion = new Sesion(fila.id(), fila.nombre(), fila.rol());
        return Map.of("mensaje", "Autenticacion satisfactoria",
                "token", sesiones.crear(sesion),
                "usuario", sesion);
    }

    @GetMapping("/yo")
    public Sesion yo(@RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        return sesion;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void salir(@RequestHeader("Authorization") String encabezado) {
        sesiones.cerrar(encabezado.substring(7));
    }
}
