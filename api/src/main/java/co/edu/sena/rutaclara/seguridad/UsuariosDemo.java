package co.edu.sena.rutaclara.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

/** En desarrollo, cifra la clave de demostracion de los usuarios que traen un valor de ejemplo. */
@Configuration
public class UsuariosDemo {

    @Bean
    ApplicationRunner asignarClaveDemo(JdbcClient bd, PasswordEncoder codificador,
            @Value("${rutaclara.clave-demo}") String claveDemo) {
        return argumentos -> {
            if (!claveDemo.isBlank()) {
                bd.sql("UPDATE usuario SET clave_hash = ? WHERE clave_hash = 'HASH_DE_EJEMPLO'")
                        .param(codificador.encode(claveDemo))
                        .update();
            }
        };
    }
}
