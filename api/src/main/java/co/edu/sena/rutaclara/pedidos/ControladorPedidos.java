package co.edu.sena.rutaclara.pedidos;

import co.edu.sena.rutaclara.seguridad.Sesion;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Servicios web del modulo de pedidos y consulta publica de seguimiento. */
@RestController
@RequestMapping("/api")
public class ControladorPedidos {

    private final ServicioPedidos servicio;

    public ControladorPedidos(ServicioPedidos servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/pedidos")
    public List<Pedidos.Resumen> listar(@RequestParam(required = false) Estado estado,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        return servicio.listar(estado, sesion);
    }

    @GetMapping("/pedidos/{guia}")
    public Pedidos.Detalle consultar(@PathVariable String guia, @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        return servicio.consultar(guia, sesion);
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pedidos.Detalle crear(@Valid @RequestBody Pedidos.NuevoPedido nuevo,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        return servicio.crear(nuevo, sesion);
    }

    @PutMapping("/pedidos/{guia}")
    public Pedidos.Detalle modificar(@PathVariable String guia, @Valid @RequestBody Pedidos.CambiosPedido cambios,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        return servicio.modificar(guia, cambios, sesion);
    }

    @DeleteMapping("/pedidos/{guia}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String guia, @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        servicio.eliminar(guia);
    }

    @PatchMapping("/pedidos/{guia}/estado")
    public Pedidos.Detalle cambiarEstado(@PathVariable String guia, @Valid @RequestBody Pedidos.CambioEstado cambio,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        return servicio.cambiarEstado(guia, cambio.estado(), cambio.comentario(), sesion);
    }

    @PostMapping("/pedidos/{guia}/asignacion")
    public Pedidos.Detalle asignar(@PathVariable String guia, @Valid @RequestBody Pedidos.Asignacion asignacion,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        return servicio.asignar(guia, asignacion.idRepartidor(), sesion);
    }

    @GetMapping("/publico/seguimiento/{guia}")
    public List<Pedidos.Movimiento> seguimiento(@PathVariable String guia) {
        return servicio.historialPublico(guia);
    }
}
