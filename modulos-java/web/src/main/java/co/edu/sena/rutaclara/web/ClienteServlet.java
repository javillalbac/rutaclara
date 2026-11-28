package co.edu.sena.rutaclara.web;

import co.edu.sena.rutaclara.datos.ClienteDao;
import co.edu.sena.rutaclara.datos.DatosException;
import co.edu.sena.rutaclara.modelo.Cliente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Controlador de clientes.
 * GET: consulta (lista, busqueda y carga del formulario). POST: guarda y elimina.
 */
@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/vistas/clientes.jsp";

    private final transient ClienteDao dao = new ClienteDao();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        HttpSession sesion = peticion.getSession();
        if (sesion.getAttribute("ficha") == null) {
            // Ficha anti-CSRF: los formularios POST deben devolverla
            sesion.setAttribute("ficha", UUID.randomUUID().toString());
        }
        // El mensaje de exito se muestra una sola vez despues de redirigir
        peticion.setAttribute("mensaje", sesion.getAttribute("mensaje"));
        sesion.removeAttribute("mensaje");
        try {
            String editar = peticion.getParameter("editar");
            if (editar != null) {
                dao.consultar(numero(editar)).ifPresent(c -> peticion.setAttribute("cliente", c));
            }
        } catch (DatosException e) {
            peticion.setAttribute("errores", List.of(e.getMessage()));
        }
        mostrar(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        HttpSession sesion = peticion.getSession();
        Object ficha = sesion.getAttribute("ficha");
        if (ficha == null || !ficha.equals(peticion.getParameter("ficha"))) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario vencido o no valido");
            return;
        }
        int id = numero(peticion.getParameter("id"));
        try {
            if ("eliminar".equals(peticion.getParameter("accion"))) {
                sesion.setAttribute("mensaje", dao.eliminar(id) ? "Cliente eliminado." : "El cliente ya no existe.");
            } else {
                Cliente cliente = new Cliente(id, peticion.getParameter("nombre"), peticion.getParameter("telefono"),
                        peticion.getParameter("correo"), peticion.getParameter("autoriza") != null);
                List<String> errores = cliente.validar();
                if (!errores.isEmpty()) {
                    peticion.setAttribute("errores", errores);
                    peticion.setAttribute("cliente", cliente);
                    mostrar(peticion, respuesta);
                    return;
                }
                if (id == 0) {
                    dao.insertar(cliente);
                    sesion.setAttribute("mensaje", "Cliente registrado.");
                } else {
                    sesion.setAttribute("mensaje",
                            dao.actualizar(cliente) ? "Cliente actualizado." : "El cliente ya no existe.");
                }
            }
            // Redireccion tras POST: evita enviar dos veces el formulario al recargar
            respuesta.sendRedirect(peticion.getContextPath() + "/clientes");
        } catch (DatosException e) {
            peticion.setAttribute("errores", List.of(e.getMessage()));
            mostrar(peticion, respuesta);
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            peticion.setAttribute("clientes", dao.buscar(peticion.getParameter("buscar")));
        } catch (DatosException e) {
            log(e.getMessage(), e);
            peticion.setAttribute("errores", List.of(e.getMessage()));
        }
        peticion.getRequestDispatcher(VISTA).forward(peticion, respuesta);
    }

    private int numero(String texto) {
        try {
            return texto == null || texto.isBlank() ? 0 : Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
