package co.edu.sena.rutaclara.seguridad;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Emite y valida tokens aleatorios con vencimiento. Se guardan en memoria del servidor. */
@Service
public class ServicioSesiones {

    private record Entrada(Sesion sesion, Instant vence) { }

    private final Map<String, Entrada> activas = new ConcurrentHashMap<>();
    private final SecureRandom aleatorio = new SecureRandom();
    private final Duration duracion;

    public ServicioSesiones(@Value("${rutaclara.minutos-sesion}") long minutos) {
        this.duracion = Duration.ofMinutes(minutos);
    }

    public String crear(Sesion sesion) {
        activas.values().removeIf(entrada -> entrada.vence().isBefore(Instant.now()));
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        activas.put(token, new Entrada(sesion, Instant.now().plus(duracion)));
        return token;
    }

    public Optional<Sesion> buscar(String token) {
        return Optional.ofNullable(activas.get(token))
                .filter(entrada -> entrada.vence().isAfter(Instant.now()))
                .map(Entrada::sesion);
    }

    public void cerrar(String token) {
        activas.remove(token);
    }
}
