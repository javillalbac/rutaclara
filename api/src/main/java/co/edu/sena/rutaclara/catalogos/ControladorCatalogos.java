package co.edu.sena.rutaclara.catalogos;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Listas de apoyo para los formularios. */
@RestController
@RequestMapping("/api/catalogos")
public class ControladorCatalogos {

    private final JdbcClient bd;

    public ControladorCatalogos(JdbcClient bd) {
        this.bd = bd;
    }

    @GetMapping
    public Map<String, List<Map<String, Object>>> consultar() {
        return Map.of(
                "productos", lista("SELECT id_producto AS id, nombre, precio FROM producto ORDER BY nombre"),
                "repartidores", lista("""
                        SELECT r.id_usuario AS id, u.nombre, r.tipo_vehiculo AS vehiculo
                          FROM repartidor r JOIN usuario u ON u.id_usuario = r.id_usuario
                         WHERE r.disponible ORDER BY u.nombre"""),
                "tiposNovedad", lista("SELECT id_tipo_novedad AS id, nombre FROM tipo_novedad ORDER BY nombre"));
    }

    private List<Map<String, Object>> lista(String sql) {
        return bd.sql(sql).query().listOfRows();
    }
}
