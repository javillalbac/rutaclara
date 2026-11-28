package co.edu.sena.autenticacion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Pruebas del registro y del inicio de sesion con una base de datos en memoria. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pruebas")
@AutoConfigureMockMvc
class ServicioWebTest {

    @Autowired
    private MockMvc web;

    private ResultActions enviar(String ruta, String usuario, String clave) throws Exception {
        String cuerpo = "{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}";
        return web.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    void registroEInicioDeSesion() throws Exception {
        enviar("/api/registro", "aprendiz", "Clave-segura-1").andExpect(status().isCreated());
        enviar("/api/registro", "APRENDIZ", "Clave-segura-1").andExpect(status().isConflict());
        enviar("/api/login", "aprendiz", "Clave-segura-1").andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Autenticacion satisfactoria"));
        enviar("/api/login", "aprendiz", "otra-clave").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Error en la autenticacion"));
        enviar("/api/login", "nadie", "Clave-segura-1").andExpect(status().isUnauthorized());
    }

    @Test
    void validaLosDatos() throws Exception {
        enviar("/api/registro", "ab", "Clave-segura-1").andExpect(status().isBadRequest());
        enviar("/api/registro", "usuario<>", "Clave-segura-1").andExpect(status().isBadRequest());
        enviar("/api/registro", "usuario2", "corta").andExpect(status().isBadRequest());
        enviar("/api/login", "", "").andExpect(status().isBadRequest());
    }
}
