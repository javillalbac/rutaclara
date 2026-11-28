package co.edu.sena.rutaclara;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;

/** Pruebas de integracion contra la base de datos local (requiere MariaDB o MySQL encendido). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegracionTest {

    @Autowired
    private TestRestTemplate http;

    private ResponseEntity<JsonNode> enviar(HttpMethod metodo, String ruta, Object cuerpo, String token) {
        http.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        HttpHeaders encabezados = new HttpHeaders();
        if (token != null) {
            encabezados.setBearerAuth(token);
        }
        return http.exchange(ruta, metodo, new HttpEntity<>(cuerpo, encabezados), JsonNode.class);
    }

    private String ingresar(String correo) {
        var respuesta = enviar(HttpMethod.POST, "/api/auth/login",
                Map.of("correo", correo, "clave", "demo1234"), null);
        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        return respuesta.getBody().get("token").asText();
    }

    private int estado(HttpMethod metodo, String ruta, Object cuerpo, String token) {
        return enviar(metodo, ruta, cuerpo, token).getStatusCode().value();
    }

    @Test
    @DisplayName("HU01 Autenticacion: rechaza clave errada y peticiones sin token")
    void autenticacion() {
        var mala = enviar(HttpMethod.POST, "/api/auth/login",
                Map.of("correo", "coordina@ejemplo.com", "clave", "incorrecta"), null);
        assertThat(mala.getStatusCode().value()).isEqualTo(401);
        assertThat(mala.getBody().get("error").asText()).isEqualTo("Error en la autenticacion");
        assertThat(estado(HttpMethod.GET, "/api/pedidos", null, null)).isEqualTo(401);
        assertThat(estado(HttpMethod.GET, "/api/pedidos", null, "token-falso")).isEqualTo(401);
    }

    @Test
    @DisplayName("HU02 Clientes: crear, validar, actualizar y eliminar")
    void clientes() {
        String token = ingresar("coordina@ejemplo.com");
        String telefono = "32" + String.format("%08d", System.nanoTime() % 100_000_000);
        var invalido = enviar(HttpMethod.POST, "/api/clientes",
                Map.of("nombre", "<script>", "telefono", "12", "correo", "x", "autorizaDatos", false), token);
        assertThat(invalido.getStatusCode().value()).isEqualTo(400);
        assertThat(invalido.getBody().get("campos").size()).isEqualTo(4);

        Map<String, Object> datos = Map.of("nombre", "Cliente Prueba", "telefono", telefono, "autorizaDatos", true);
        var creado = enviar(HttpMethod.POST, "/api/clientes", datos, token);
        assertThat(creado.getStatusCode().value()).isEqualTo(201);
        int id = creado.getBody().get("id").asInt();
        assertThat(estado(HttpMethod.POST, "/api/clientes", datos, token)).isEqualTo(409);
        var cambiado = enviar(HttpMethod.PUT, "/api/clientes/" + id,
                Map.of("nombre", "Cliente Editado", "telefono", telefono, "autorizaDatos", true), token);
        assertThat(cambiado.getBody().get("nombre").asText()).isEqualTo("Cliente Editado");
        assertThat(estado(HttpMethod.DELETE, "/api/clientes/" + id, null, token)).isEqualTo(204);
        assertThat(estado(HttpMethod.GET, "/api/clientes/" + id, null, token)).isEqualTo(404);
    }

    @Test
    @DisplayName("HU03 a HU06 Ciclo completo de un pedido con permisos y novedades")
    void cicloDePedido() {
        String coordina = ingresar("coordina@ejemplo.com");
        String reparto = ingresar("reparto1@ejemplo.com");
        String otro = ingresar("reparto2@ejemplo.com");
        Map<String, Object> pedido = Map.of("idCliente", 1,
                "direccion", Map.of("departamento", "Cundinamarca", "municipio", "Girardot", "detalle", "Calle 2"),
                "formaPago", "CONTRAENTREGA", "items", List.of(Map.of("idProducto", 1, "cantidad", 2)));
        assertThat(estado(HttpMethod.POST, "/api/pedidos", pedido, reparto)).isEqualTo(403);
        var creado = enviar(HttpMethod.POST, "/api/pedidos", pedido, coordina);
        assertThat(creado.getStatusCode().value()).isEqualTo(201);
        String guia = creado.getBody().at("/resumen/guia").asText();
        assertThat(guia).matches("UM-\\d{6}");
        assertThat(creado.getBody().at("/resumen/valorTotal").asInt()).isEqualTo(90000);
        String ruta = "/api/pedidos/" + guia;

        // No se puede entregar sin haber salido
        assertThat(estado(HttpMethod.PATCH, ruta + "/estado", Map.of("estado", "ENTREGADO"), coordina)).isEqualTo(409);
        assertThat(estado(HttpMethod.POST, ruta + "/asignacion", Map.of("idRepartidor", 3), coordina)).isEqualTo(200);
        assertThat(estado(HttpMethod.GET, ruta, null, otro)).isEqualTo(403);
        assertThat(estado(HttpMethod.PATCH, ruta + "/estado", Map.of("estado", "EN_RUTA"), otro)).isEqualTo(403);
        assertThat(estado(HttpMethod.PATCH, ruta + "/estado", Map.of("estado", "EN_RUTA"), reparto)).isEqualTo(200);

        var novedad = enviar(HttpMethod.POST, "/api/novedades",
                Map.of("guia", guia, "idTipo", 2, "descripcion", "Nadie recibe en la direccion"), reparto);
        assertThat(novedad.getStatusCode().value()).isEqualTo(201);
        int idNovedad = novedad.getBody().get("id").asInt();
        assertThat(estado(HttpMethod.PUT, "/api/novedades/" + idNovedad + "/solucion",
                Map.of("solucion", "Se reprograma"), coordina)).isEqualTo(200);
        assertThat(estado(HttpMethod.PATCH, ruta + "/estado", Map.of("estado", "EN_RUTA"), reparto)).isEqualTo(200);
        var entregado = enviar(HttpMethod.PATCH, ruta + "/estado", Map.of("estado", "ENTREGADO"), reparto);
        assertThat(entregado.getStatusCode().value()).isEqualTo(200);
        // El pedido entregado queda cerrado y conserva su repartidor
        var finalizado = enviar(HttpMethod.GET, ruta, null, coordina).getBody();
        assertThat(finalizado.at("/resumen/estado").asText()).isEqualTo("ENTREGADO");
        assertThat(finalizado.get("historial").size()).isEqualTo(6);
        assertThat(estado(HttpMethod.DELETE, ruta, null, coordina)).isEqualTo(409);

        var publico = enviar(HttpMethod.GET, "/api/publico/seguimiento/" + guia, null, null);
        assertThat(publico.getBody().size()).isEqualTo(6);
        assertThat(publico.getBody().get(0).get("usuario").isNull()).isTrue();
    }

    @Test
    @DisplayName("HU07 Validaciones de pedido: fechas, cantidades, listas vacias y modificacion")
    void validacionesDePedido() {
        String token = ingresar("coordina@ejemplo.com");
        Map<String, Object> malo = Map.of("idCliente", 1,
                "direccion", Map.of("departamento", "", "municipio", "x".repeat(61), "detalle", "Calle"),
                "formaPago", "FIADO", "fechaPrometida", "2020-01-01", "items", List.of());
        var respuesta = enviar(HttpMethod.POST, "/api/pedidos", malo, token);
        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        assertThat(respuesta.getBody().get("campos").size()).isEqualTo(5);
        assertThat(estado(HttpMethod.GET, "/api/pedidos/UM-999999", null, token)).isEqualTo(404);

        Map<String, Object> bueno = Map.of("idCliente", 1,
                "direccion", Map.of("departamento", "Tolima", "municipio", "Ibague", "detalle", "Calle 3"),
                "formaPago", "PAGADO", "items", List.of(Map.of("idProducto", 2, "cantidad", 1)));
        String guia = enviar(HttpMethod.POST, "/api/pedidos", bueno, token).getBody().at("/resumen/guia").asText();
        var modificado = enviar(HttpMethod.PUT, "/api/pedidos/" + guia, Map.of("observaciones", "Llamar antes"), token);
        assertThat(modificado.getBody().get("observaciones").asText()).isEqualTo("Llamar antes");
        assertThat(estado(HttpMethod.DELETE, "/api/pedidos/" + guia, null, token)).isEqualTo(204);
    }
}
