package co.edu.sena.rutaclara.novedades;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import co.edu.sena.rutaclara.pedidos.ServicioPedidos;
import co.edu.sena.rutaclara.seguridad.Sesion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Registro y solucion de novedades de entrega. */
@RestController
@RequestMapping("/api/novedades")
public class ControladorNovedades {

    public record NuevaNovedad(
            @NotBlank String guia,
            @NotNull @Positive Integer idTipo,
            @NotBlank @Size(min = 10, max = 250) String descripcion) { }

    public record Solucion(@NotBlank @Size(min = 5, max = 250) String solucion) { }

    public record Novedad(int id, String guia, String tipo, String descripcion, LocalDateTime fechaReporte,
            String solucion) { }

    private static final String SELECCION = """
            SELECT n.id_novedad AS id, p.numero_guia AS guia, t.nombre AS tipo, n.descripcion,
                   n.fecha_reporte, n.solucion
              FROM novedad n JOIN pedido p ON p.id_pedido = n.id_pedido
              JOIN tipo_novedad t ON t.id_tipo_novedad = n.id_tipo_novedad
            """;

    private final JdbcClient bd;
    private final ServicioPedidos pedidos;

    public ControladorNovedades(JdbcClient bd, ServicioPedidos pedidos) {
        this.bd = bd;
        this.pedidos = pedidos;
    }

    @GetMapping
    public List<Novedad> listar(@RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        Integer repartidor = sesion.esRepartidor() ? sesion.idUsuario() : null;
        return bd.sql(SELECCION + " WHERE (:r IS NULL OR n.reportada_por = :r) ORDER BY n.id_novedad DESC")
                .param("r", repartidor).query(Novedad.class).list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Novedad reportar(@Valid @RequestBody NuevaNovedad nueva,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        String tipo = bd.sql("SELECT nombre FROM tipo_novedad WHERE id_tipo_novedad = ?")
                .param(nueva.idTipo()).query(String.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("El tipo de novedad no existe"));
        int idPedido = pedidos.marcarNovedad(nueva.guia(), tipo, sesion);
        var llave = new GeneratedKeyHolder();
        bd.sql("INSERT INTO novedad (id_pedido, id_tipo_novedad, reportada_por, descripcion) VALUES (?, ?, ?, ?)")
                .params(idPedido, nueva.idTipo(), sesion.idUsuario(), nueva.descripcion().trim())
                .update(llave);
        return buscar(llave.getKey().intValue());
    }

    @PutMapping("/{id}/solucion")
    public Novedad solucionar(@PathVariable int id, @Valid @RequestBody Solucion datos,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        if (buscar(id).solucion() != null) {
            throw ErrorNegocio.conflicto("La novedad ya fue solucionada");
        }
        bd.sql("UPDATE novedad SET solucion = ?, fecha_solucion = NOW() WHERE id_novedad = ?")
                .params(datos.solucion().trim(), id).update();
        return buscar(id);
    }

    private Novedad buscar(int id) {
        return bd.sql(SELECCION + " WHERE n.id_novedad = ?").param(id).query(Novedad.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("La novedad no existe"));
    }
}
