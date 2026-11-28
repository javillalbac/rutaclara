package co.edu.sena.rutaclara.clientes;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import co.edu.sena.rutaclara.seguridad.Sesion;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Operaciones de insercion, consulta, actualizacion y eliminacion de clientes. */
@RestController
@RequestMapping("/api/clientes")
public class ControladorClientes {

    private static final String SELECCION =
            "SELECT id_cliente AS id, nombre, telefono, correo, autoriza_datos FROM cliente";

    private final JdbcClient bd;

    public ControladorClientes(JdbcClient bd) {
        this.bd = bd;
    }

    @GetMapping
    public List<Cliente> listar(@RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        return bd.sql(SELECCION + " ORDER BY nombre").query(Cliente.class).list();
    }

    @GetMapping("/{id}")
    public Cliente consultar(@PathVariable int id, @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        return buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody Cliente nuevo, @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        var llave = new GeneratedKeyHolder();
        bd.sql("INSERT INTO cliente (nombre, telefono, correo, autoriza_datos) VALUES (?, ?, ?, ?)")
                .params(nuevo.nombre().trim(), nuevo.telefono(), nuevo.correo(), nuevo.autorizaDatos())
                .update(llave);
        return buscar(llave.getKey().intValue());
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable int id, @Valid @RequestBody Cliente datos,
            @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        buscar(id);
        bd.sql("UPDATE cliente SET nombre = ?, telefono = ?, correo = ?, autoriza_datos = ? WHERE id_cliente = ?")
                .params(datos.nombre().trim(), datos.telefono(), datos.correo(), datos.autorizaDatos(), id)
                .update();
        return buscar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable int id, @RequestAttribute(Sesion.ATRIBUTO) Sesion sesion) {
        sesion.exigirRol("ADMINISTRADOR", "COORDINADOR");
        buscar(id);
        // La llave foranea impide borrar clientes con pedidos (responde 409)
        bd.sql("DELETE FROM cliente WHERE id_cliente = ?").param(id).update();
    }

    private Cliente buscar(int id) {
        return bd.sql(SELECCION + " WHERE id_cliente = ?").param(id).query(Cliente.class).optional()
                .orElseThrow(() -> ErrorNegocio.noEncontrado("El cliente no existe"));
    }
}
