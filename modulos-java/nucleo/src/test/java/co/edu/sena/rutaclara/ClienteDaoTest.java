package co.edu.sena.rutaclara;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.sena.rutaclara.datos.ClienteDao;
import co.edu.sena.rutaclara.datos.DatosException;
import co.edu.sena.rutaclara.modelo.Cliente;
import org.junit.jupiter.api.Test;

/** Requiere la base de datos entregas_um encendida. */
class ClienteDaoTest {

    private final ClienteDao dao = new ClienteDao();

    @Test
    void cicloCompletoDeUnCliente() throws DatosException {
        String telefono = "33" + String.format("%08d", System.nanoTime() % 100_000_000);
        int id = dao.insertar(new Cliente(0, "Prueba JDBC", telefono, null, true));
        assertEquals("Prueba JDBC", dao.consultar(id).orElseThrow().nombre());
        assertEquals(1, dao.buscar(telefono).size());
        assertThrows(DatosException.class, () -> dao.insertar(new Cliente(0, "Repetido", telefono, null, true)));
        assertTrue(dao.actualizar(new Cliente(id, "Editado", telefono, "a@ejemplo.com", true)));
        assertEquals("a@ejemplo.com", dao.consultar(id).orElseThrow().correo());
        assertTrue(dao.eliminar(id));
        assertFalse(dao.consultar(id).isPresent());
        assertFalse(dao.eliminar(id));
    }

    @Test
    void noPermiteInyeccionSqlNiEliminarClientesConPedidos() throws DatosException {
        assertTrue(dao.buscar("' OR '1'='1").isEmpty());
        assertTrue(dao.buscar("%").isEmpty());
        assertThrows(DatosException.class, () -> dao.eliminar(1));
    }

    @Test
    void validaLosDatos() {
        assertEquals(4, new Cliente(0, "<b>", "123", "mal", false).validar().size());
        assertTrue(new Cliente(0, "María Peña", "3001234567", "", true).validar().isEmpty());
        assertEquals(1, new Cliente(0, "x".repeat(81), "3001234567", null, true).validar().size());
    }
}
