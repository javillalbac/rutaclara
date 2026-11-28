package co.edu.sena.rutaclara.pedidos;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import co.edu.sena.rutaclara.pedidos.Pedidos.Detalle;
import co.edu.sena.rutaclara.pedidos.Pedidos.Linea;
import co.edu.sena.rutaclara.pedidos.Pedidos.Movimiento;
import co.edu.sena.rutaclara.pedidos.Pedidos.NuevoPedido;
import co.edu.sena.rutaclara.pedidos.Pedidos.Resumen;
import co.edu.sena.rutaclara.seguridad.Sesion;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de los pedidos. Cada cambio de estado queda en el historial. */
@Service
public class ServicioPedidos {

    private static final String SELECCION = """
            SELECT p.numero_guia AS guia, c.nombre AS cliente, d.municipio, e.codigo AS estado,
                   u.nombre AS repartidor, a.id_repartidor, p.forma_pago,
                   (SELECT SUM(x.cantidad * x.precio_unitario)
                      FROM detalle_pedido x WHERE x.id_pedido = p.id_pedido) AS valor_total,
                   p.fecha_prometida
              FROM pedido p
              JOIN cliente c ON c.id_cliente = p.id_cliente
              JOIN direccion d ON d.id_direccion = p.id_direccion
              JOIN estado e ON e.id_estado = p.id_estado_actual
              LEFT JOIN asignacion a ON a.id_pedido = p.id_pedido AND a.activa
              LEFT JOIN usuario u ON u.id_usuario = a.id_repartidor
            """;

    private record Cabecera(int id, String estado) { }

    private final JdbcClient bd;

    public ServicioPedidos(JdbcClient bd) {
        this.bd = bd;
    }

    /** Lista los pedidos; un repartidor solo ve los suyos. */
    public List<Resumen> listar(Estado estado, Sesion sesion) {
        Integer codigoEstado = estado == null ? null : estado.getId();
        Integer repartidor = sesion.esRepartidor() ? sesion.idUsuario() : null;
        return bd.sql(SELECCION + """
                 WHERE (:estado IS NULL OR p.id_estado_actual = :estado)
                   AND (:repartidor IS NULL OR a.id_repartidor = :repartidor)
                 ORDER BY p.id_pedido DESC""")
                .param("estado", codigoEstado)
                .param("repartidor", repartidor)
                .query(Resumen.class)
                .list();
    }

    public Detalle consultar(String guia, Sesion sesion) {
        Resumen resumen = resumen(guia);
        verificarAcceso(resumen, sesion);
        int id = cabecera(guia).id();
        var contacto = bd.sql("""
                SELECT c.telefono, CONCAT(d.detalle, ', ', d.municipio) AS direccion, p.observaciones
                  FROM pedido p JOIN cliente c ON c.id_cliente = p.id_cliente
                  JOIN direccion d ON d.id_direccion = p.id_direccion
                 WHERE p.id_pedido = ?""").param(id).query().singleRow();
        List<Linea> items = bd.sql("""
                SELECT pr.nombre AS producto, d.cantidad, d.precio_unitario
                  FROM detalle_pedido d JOIN producto pr ON pr.id_producto = d.id_producto
                 WHERE d.id_pedido = ?""").param(id).query(Linea.class).list();
        return new Detalle(resumen, (String) contacto.get("telefono"), (String) contacto.get("direccion"),
                (String) contacto.get("observaciones"), items, historial(id));
    }

    public List<Movimiento> historialPublico(String guia) {
        // Sin nombres ni comentarios: la consulta publica no expone datos personales
        return historial(cabecera(guia).id()).stream()
                .map(m -> new Movimiento(m.estado(), m.fecha(), null, null))
                .toList();
    }

    @Transactional
    public Detalle crear(NuevoPedido nuevo, Sesion sesion) {
        if (bd.sql("SELECT COUNT(*) FROM cliente WHERE id_cliente = ? AND autoriza_datos")
                .param(nuevo.idCliente()).query(Integer.class).single() == 0) {
            throw ErrorNegocio.noEncontrado("El cliente no existe o no autorizo el uso de sus datos");
        }
        if (nuevo.items().stream().map(Pedidos.Item::idProducto).distinct().count() != nuevo.items().size()) {
            throw ErrorNegocio.conflicto("Hay productos repetidos en el pedido");
        }
        var llaveDireccion = new GeneratedKeyHolder();
        var direccion = nuevo.direccion();
        bd.sql("INSERT INTO direccion (id_cliente, departamento, municipio, barrio, detalle) VALUES (?,?,?,?,?)")
                .params(nuevo.idCliente(), direccion.departamento(), direccion.municipio(), direccion.barrio(),
                        direccion.detalle())
                .update(llaveDireccion);

        // La guia se arma con el id generado; primero se guarda una provisional unica
        var llave = new GeneratedKeyHolder();
        bd.sql("""
                INSERT INTO pedido (numero_guia, id_cliente, id_direccion, forma_pago, fecha_prometida, observaciones)
                VALUES (CONCAT('TMP', LEFT(UUID(), 17)), ?, ?, ?, ?, ?)""")
                .params(nuevo.idCliente(), llaveDireccion.getKey().intValue(), nuevo.formaPago(),
                        nuevo.fechaPrometida(), nuevo.observaciones())
                .update(llave);
        int id = llave.getKey().intValue();
        String guia = String.format("UM-%06d", id);
        bd.sql("UPDATE pedido SET numero_guia = ? WHERE id_pedido = ?").params(guia, id).update();

        for (Pedidos.Item item : nuevo.items()) {
            BigDecimal precio = bd.sql("SELECT precio FROM producto WHERE id_producto = ?")
                    .param(item.idProducto()).query(BigDecimal.class).optional()
                    .orElseThrow(() -> ErrorNegocio.noEncontrado("El producto " + item.idProducto() + " no existe"));
            bd.sql("INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?,?,?,?)")
                    .params(id, item.idProducto(), item.cantidad(), precio)
                    .update();
        }
        registrarMovimiento(id, Estado.REGISTRADO, sesion, "Pedido creado");
        return consultar(guia, sesion);
    }

    @Transactional
    public Detalle modificar(String guia, Pedidos.CambiosPedido cambios, Sesion sesion) {
        Cabecera pedido = cabeceraBloqueada(guia);
        if (Estado.valueOf(pedido.estado()).siguientes().isEmpty()) {
            throw ErrorNegocio.conflicto("No se puede modificar un pedido finalizado");
        }
        bd.sql("UPDATE pedido SET fecha_prometida = ?, observaciones = ? WHERE id_pedido = ?")
                .params(cambios.fechaPrometida(), cambios.observaciones(), pedido.id())
                .update();
        return consultar(guia, sesion);
    }

    /** Solo se eliminan pedidos que aun no han salido (registrados o cancelados). */
    @Transactional
    public void eliminar(String guia) {
        Cabecera pedido = cabeceraBloqueada(guia);
        Estado estado = Estado.valueOf(pedido.estado());
        if (estado != Estado.REGISTRADO && estado != Estado.CANCELADO) {
            throw ErrorNegocio.conflicto("Solo se eliminan pedidos registrados o cancelados");
        }
        bd.sql("DELETE FROM pedido WHERE id_pedido = ?").param(pedido.id()).update();
    }

    @Transactional
    public Detalle cambiarEstado(String guia, Estado destino, String comentario, Sesion sesion) {
        Cabecera pedido = cabeceraBloqueada(guia);
        verificarAcceso(resumen(guia), sesion);
        if (destino == Estado.ASIGNADO || destino == Estado.NOVEDAD) {
            throw ErrorNegocio.conflicto("Use el servicio de asignacion o de novedades para ese estado");
        }
        if (sesion.esRepartidor() && destino == Estado.CANCELADO) {
            throw ErrorNegocio.prohibido();
        }
        aplicar(pedido, destino, comentario, sesion);
        return consultar(guia, sesion);
    }

    @Transactional
    public Detalle asignar(String guia, int idRepartidor, Sesion sesion) {
        Cabecera pedido = cabeceraBloqueada(guia);
        Estado actual = Estado.valueOf(pedido.estado());
        if (actual != Estado.REGISTRADO && actual != Estado.ASIGNADO) {
            throw ErrorNegocio.conflicto("Solo se asignan pedidos registrados o aun no despachados");
        }
        String nombre = bd.sql("""
                SELECT u.nombre FROM repartidor r JOIN usuario u ON u.id_usuario = r.id_usuario
                 WHERE r.id_usuario = ? AND r.disponible AND u.activo""")
                .param(idRepartidor).query(String.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("El repartidor no existe o no esta disponible"));
        bd.sql("UPDATE asignacion SET activa = FALSE WHERE id_pedido = ?").param(pedido.id()).update();
        bd.sql("INSERT INTO asignacion (id_pedido, id_repartidor, asignado_por) VALUES (?, ?, ?)")
                .params(pedido.id(), idRepartidor, sesion.idUsuario())
                .update();
        registrarMovimiento(pedido.id(), Estado.ASIGNADO, sesion, "Asignado a " + nombre);
        return consultar(guia, sesion);
    }

    /** Pasa un pedido a NOVEDAD; lo usa el modulo de novedades dentro de su transaccion. */
    @Transactional
    public int marcarNovedad(String guia, String comentario, Sesion sesion) {
        Cabecera pedido = cabeceraBloqueada(guia);
        verificarAcceso(resumen(guia), sesion);
        aplicar(pedido, Estado.NOVEDAD, comentario, sesion);
        return pedido.id();
    }

    private void aplicar(Cabecera pedido, Estado destino, String comentario, Sesion sesion) {
        Estado actual = Estado.valueOf(pedido.estado());
        if (!actual.puedePasarA(destino)) {
            throw ErrorNegocio.conflicto("No se puede pasar de " + actual + " a " + destino);
        }
        registrarMovimiento(pedido.id(), destino, sesion, comentario);
    }

    private void registrarMovimiento(int idPedido, Estado estado, Sesion sesion, String comentario) {
        bd.sql("UPDATE pedido SET id_estado_actual = ? WHERE id_pedido = ?").params(estado.getId(), idPedido).update();
        bd.sql("INSERT INTO historial_estado (id_pedido, id_estado, id_usuario, comentario) VALUES (?, ?, ?, ?)")
                .params(idPedido, estado.getId(), sesion.idUsuario(), comentario)
                .update();
    }

    private void verificarAcceso(Resumen resumen, Sesion sesion) {
        if (sesion.esRepartidor() && !Integer.valueOf(sesion.idUsuario()).equals(resumen.idRepartidor())) {
            throw ErrorNegocio.prohibido();
        }
    }

    private Resumen resumen(String guia) {
        return bd.sql(SELECCION + " WHERE p.numero_guia = ?").param(guia).query(Resumen.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("No existe un pedido con la guia " + guia));
    }

    private Cabecera cabecera(String guia) {
        return buscarCabecera(guia, "");
    }

    private Cabecera cabeceraBloqueada(String guia) {
        return buscarCabecera(guia, " FOR UPDATE");
    }

    private Cabecera buscarCabecera(String guia, String bloqueo) {
        return bd.sql("""
                SELECT p.id_pedido AS id, e.codigo AS estado
                  FROM pedido p JOIN estado e ON e.id_estado = p.id_estado_actual
                 WHERE p.numero_guia = ?""" + bloqueo)
                .param(guia).query(Cabecera.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("No existe un pedido con la guia " + guia));
    }

    private List<Movimiento> historial(int idPedido) {
        return bd.sql("""
                SELECT e.codigo AS estado, h.fecha_hora AS fecha, u.nombre AS usuario, h.comentario
                  FROM historial_estado h JOIN estado e ON e.id_estado = h.id_estado
                  JOIN usuario u ON u.id_usuario = h.id_usuario
                 WHERE h.id_pedido = ? ORDER BY h.fecha_hora, h.id_historial""")
                .param(idPedido).query(Movimiento.class).list();
    }
}
