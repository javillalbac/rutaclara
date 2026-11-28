package co.edu.sena.rutaclara.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** CORS para el front-end y control de acceso mediante el encabezado Authorization. */
@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private final ServicioSesiones sesiones;
    private final String origenWeb;

    public ConfiguracionWeb(ServicioSesiones sesiones, @Value("${rutaclara.origen-web}") String origenWeb) {
        this.sesiones = sesiones;
        this.origenWeb = origenWeb;
    }

    @Bean
    public static PasswordEncoder codificadorClaves() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**").allowedOrigins(origenWeb)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object destino)
                    throws Exception {
                if ("OPTIONS".equals(peticion.getMethod())) {
                    return true;
                }
                String encabezado = peticion.getHeader("Authorization");
                if (encabezado != null && encabezado.startsWith("Bearer ")) {
                    var sesion = sesiones.buscar(encabezado.substring(7));
                    if (sesion.isPresent()) {
                        peticion.setAttribute(Sesion.ATRIBUTO, sesion.get());
                        return true;
                    }
                }
                respuesta.setStatus(HttpStatus.UNAUTHORIZED.value());
                respuesta.setContentType("application/json;charset=UTF-8");
                respuesta.getWriter().write("{\"error\":\"Debe iniciar sesion\"}");
                return false;
            }
        }).addPathPatterns("/api/**").excludePathPatterns("/api/auth/login", "/api/publico/**");
    }
}
