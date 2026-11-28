package co.edu.sena.autenticacion;

import java.util.Locale;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** Guarda las cuentas y verifica credenciales. Las claves nunca se almacenan en texto plano. */
@Service
public class ServicioCuentas {

    private final JdbcClient bd;
    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();
    /** Hash de relleno: iguala el tiempo de respuesta cuando el usuario no existe. */
    private final String hashRelleno = codificador.encode("relleno-sin-uso");

    public ServicioCuentas(JdbcClient bd) {
        this.bd = bd;
    }

    /** Crea la cuenta; la restriccion UNIQUE rechaza usuarios repetidos. */
    public void registrar(String usuario, String clave) {
        bd.sql("INSERT INTO cuenta (usuario, clave_hash) VALUES (?, ?)")
                .params(normalizar(usuario), codificador.encode(clave))
                .update();
    }

    /** Devuelve verdadero solo si el usuario existe y la clave coincide. */
    public boolean autenticar(String usuario, String clave) {
        var hash = bd.sql("SELECT clave_hash FROM cuenta WHERE usuario = ?")
                .param(normalizar(usuario))
                .query(String.class)
                .optional();
        boolean coincide = codificador.matches(clave, hash.orElse(hashRelleno));
        return hash.isPresent() && coincide;
    }

    private String normalizar(String usuario) {
        return usuario.trim().toLowerCase(Locale.ROOT);
    }
}
